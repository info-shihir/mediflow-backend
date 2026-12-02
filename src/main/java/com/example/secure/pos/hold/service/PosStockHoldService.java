package com.example.secure.pos.hold.service;

import com.example.secure.common.exception.UserInformException;
import com.example.secure.common.security.CurrentUser;
import com.example.secure.common.security.CurrentUserProvider;
import com.example.secure.inventory.entity.Batch;
import com.example.secure.inventory.service.query.BatchQueryService;
import com.example.secure.pos.hold.dto.PosHoldLineDto;
import com.example.secure.pos.hold.dto.PosHoldUpsertDto;
import com.example.secure.pos.hold.dto.response.PosHoldResponse;
import com.example.secure.pos.hold.entity.PosStockHold;
import com.example.secure.pos.hold.repository.PosStockHoldRepository;
import java.time.Instant;
import java.time.temporal.ChronoUnit;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import lombok.RequiredArgsConstructor;
import org.apache.commons.lang3.StringUtils;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class PosStockHoldService {

    public static final int HOLD_TTL_MINUTES = 30;

    private final PosStockHoldRepository holdRepository;
    private final BatchQueryService batchQueryService;
    private final CurrentUserProvider currentUserProvider;

    @Transactional
    public PosHoldResponse upsert(PosHoldUpsertDto dto) {
        if (dto == null || StringUtils.isBlank(dto.getHoldToken())) {
            throw new UserInformException("Hold token is required");
        }
        UUID token = parseToken(dto.getHoldToken());
        Instant now = Instant.now();
        Instant expiresAt = now.plus(HOLD_TTL_MINUTES, ChronoUnit.MINUTES);

        holdRepository.deleteByHoldToken(token);
        holdRepository.flush();

        List<PosHoldLineDto> lines = dto.getLines() == null ? List.of() : dto.getLines();
        Map<Long, Integer> requestedByBatch = new HashMap<>();
        for (PosHoldLineDto line : lines) {
            if (line == null || line.getBatchId() == null || line.getQty() == null || line.getQty() <= 0) {
                continue;
            }
            requestedByBatch.merge(line.getBatchId(), line.getQty(), Integer::sum);
        }

        Map<Long, Integer> heldByOthers = sumActiveHoldsExcluding(token);
        CurrentUser user = currentUserProvider.getCurrentUser();

        int saved = 0;
        for (Map.Entry<Long, Integer> entry : requestedByBatch.entrySet()) {
            Long batchId = entry.getKey();
            int qty = entry.getValue();
            Batch batch = batchQueryService.findById(batchId)
                .orElseThrow(() -> new UserInformException("Batch not found: " + batchId));
            int heldElsewhere = heldByOthers.getOrDefault(batchId, 0);
            int available = batch.getStock() - heldElsewhere;
            if (available < qty) {
                throw new UserInformException(
                    "Insufficient available stock to hold for batch " + batch.getBatchNo()
                        + ". Available: " + Math.max(available, 0) + ", Requested: " + qty
                );
            }
            String branch = StringUtils.isNotBlank(batch.getBranch()) ? batch.getBranch() : "Dhanmondi";
            PosStockHold hold = PosStockHold.builder()
                .holdToken(token)
                .batchId(batchId)
                .qty(qty)
                .branch(branch)
                .customerId(dto.getCustomerId())
                .expiresAt(expiresAt)
                .build();
            hold.setCreatedBy(user.getUsername());
            hold.setLastModifiedBy(user.getUsername());
            hold.setUserBranchId(user.getBranchId());
            hold.setUserCompanyId(user.getCompanyId());
            hold.setUserBuildingId(user.getBuildingId());
            hold.setEnabled(true);
            holdRepository.save(hold);
            saved++;
        }

        return PosHoldResponse.builder()
            .holdToken(token)
            .lineCount(saved)
            .expiresAt(expiresAt)
            .build();
    }

    @Transactional
    public void clear(String holdToken) {
        if (StringUtils.isBlank(holdToken)) {
            return;
        }
        holdRepository.deleteByHoldToken(parseToken(holdToken));
    }

    @Transactional
    public int purgeExpired() {
        return holdRepository.deleteExpired(Instant.now());
    }

    @Transactional(readOnly = true)
    public Map<Long, Integer> sumActiveHoldsExcluding(UUID excludeToken) {
        List<Object[]> rows = holdRepository.sumActiveQtyByBatchExcluding(Instant.now(), excludeToken);
        Map<Long, Integer> map = new HashMap<>();
        for (Object[] row : rows) {
            if (row == null || row.length < 2 || row[0] == null || row[1] == null) {
                continue;
            }
            Long batchId = ((Number) row[0]).longValue();
            int qty = ((Number) row[1]).intValue();
            map.put(batchId, qty);
        }
        return map;
    }

    public static UUID parseToken(String holdToken) {
        try {
            return UUID.fromString(holdToken.trim());
        } catch (IllegalArgumentException ex) {
            throw new UserInformException("Invalid hold token");
        }
    }
}

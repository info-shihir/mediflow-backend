package com.example.secure.common.sequence;

import com.example.secure.common.exception.UserInformException;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
@Transactional
public class PharmacySequenceService {

    private final PharmacySequenceRepository sequences;

    public String nextSaleId() {
        return "SL-" + next("sale");
    }

    public String nextPrescriptionId() {
        return "RX-" + next("rx");
    }

    public String nextPurchaseOrderId() {
        return "PO-" + next("po");
    }

    public String nextTransferId() {
        return "TR-" + String.format("%04d", next("transfer"));
    }

    public String nextReturnId() {
        return "RT-" + String.format("%04d", next("return"));
    }

    public long nextBatchId() {
        return next("batch");
    }

    public String nextEmployeeCode() {
        return "EMP-" + String.format("%04d", next("employee"));
    }

    public String nextBranchCode() {
        return "BR-" + String.format("%04d", next("branch"));
    }

    public String nextCustomerCode() {
        return "CUS-" + String.format("%04d", next("customer"));
    }

    private long next(String name) {
        PharmacySequence seq = sequences.findForUpdate(name)
            .orElseThrow(() -> new UserInformException("Sequence not found: " + name));
        long value = seq.takeNext();
        sequences.save(seq);
        return value;
    }
}

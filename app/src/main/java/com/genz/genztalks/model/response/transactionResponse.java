package com.genz.genztalks.model.response;

import com.genz.genztalks.model.data.transactionData;
import com.google.gson.annotations.SerializedName;

import java.util.List;

public class transactionResponse {

    @SerializedName("transactions")
    private List<transactionData> transactionDatalist;

    public transactionResponse(){}

    public List<transactionData> getTransactionDatalist() {
        return transactionDatalist;
    }
}

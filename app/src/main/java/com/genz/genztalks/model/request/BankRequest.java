package com.genz.genztalks.model.request;

import com.google.gson.annotations.SerializedName;

public class BankRequest {

    @SerializedName("bank_name")
    private String bankName;

    @SerializedName("account_number")
    private String accountNumber;

    @SerializedName("ifsc_code")
    private String ifscCode;

    @SerializedName("branch_name")
    private String branchName;

    @SerializedName("account_holder_name")
    private String accountHolderName;

    @SerializedName("card_number")
    private String cardNumber;

    @SerializedName("upi_id")
    private String upiId;

    @SerializedName("kyc_consent")
    private boolean kycConsent;

    public BankRequest(String bankName, String accountNumber, String ifscCode,
                       String branchName, String accountHolderName,
                       String cardNumber, String upiId, boolean kycConsent) {
        this.bankName = bankName;
        this.accountNumber = accountNumber;
        this.ifscCode = ifscCode;
        this.branchName = branchName;
        this.accountHolderName = accountHolderName;
        this.cardNumber = cardNumber;
        this.upiId = upiId;
        this.kycConsent = kycConsent;
    }
}
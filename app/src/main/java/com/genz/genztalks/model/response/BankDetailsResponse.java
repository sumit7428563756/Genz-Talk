package com.genz.genztalks.model.response;

import com.google.gson.annotations.SerializedName;

public class BankDetailsResponse {

    @SerializedName("success")
    private boolean success;

    @SerializedName("bank_details")
    private BankDetails bankDetails;

    public boolean isSuccess() {
        return success;
    }

    public BankDetails getBankDetails() {
        return bankDetails;
    }

    public static class BankDetails {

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

        public String getBankName() { return bankName; }
        public String getAccountNumber() { return accountNumber; }
        public String getIfscCode() { return ifscCode; }
        public String getBranchName() { return branchName; }
        public String getAccountHolderName() { return accountHolderName; }
        public String getCardNumber() { return cardNumber; }
        public String getUpiId() { return upiId; }
    }
}
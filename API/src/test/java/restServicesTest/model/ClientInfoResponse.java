package restServicesTest.model;

import com.fasterxml.jackson.annotation.JsonProperty;

public class ClientInfoResponse {
    @JsonProperty("id")
    private String id;

    @JsonProperty("name")
    private String name;

    @JsonProperty("secondname")
    private String secondname;

    @JsonProperty("surname")
    private String surname;

    @JsonProperty("birthday")
    private String birthday;

    @JsonProperty("gender")
    private String gender;

    @JsonProperty("cdiId")
    private String cdiId;

    @JsonProperty("branch")
    private Branch branch;

    @JsonProperty("email")
    private String email;

    @JsonProperty("mobileTelephone")
    private String mobileTelephone;

    @JsonProperty("authTelephone")
    private String authTelephone;

    @JsonProperty("lastSessionDate")
    private String lastSessionDate;

    @JsonProperty("INN")  // Правильно: аннотация перед полем Inn
    private String inn;

    @JsonProperty("clientsSettings")
    private ClientsSettings clientsSettings;

    @JsonProperty("passportSeries")
    private String passportSeries;

    @JsonProperty("passportNumber")
    private String passportNumber;

    @JsonProperty("showConsentBottomSheet")
    private Boolean showConsentBottomSheet;

    @JsonProperty("showConsentBottomSheetAdvert")
    private Boolean showConsentBottomSheetAdvert;

    @JsonProperty("webChatHash")
    private String webChatHash;

    @JsonProperty("hasQuestions")
    private Boolean hasQuestions;

    @JsonProperty("isResident")
    private Boolean isResident;

    @JsonProperty("showConfirmInfoLimit")
    private Boolean showConfirmInfoLimit;

    @JsonProperty("displayBrokerageProducts")
    private Boolean displayBrokerageProducts;




    public String getId() {
        return id;
    }

    public String getName() {
        return name;
    }

    public String getSecondname() {
        return secondname;
    }

    public String getSurname() {
        return surname;
    }

    public String getBirthday() {
        return birthday;
    }

    public String getGender() {
        return gender;
    }

    public String getCdiId() {
        return cdiId;
    }

    public Branch getBranch() {
        return branch;
    }

    public String getEmail() {
        return email;
    }

    public String getMobileTelephone() {
        return mobileTelephone;
    }

    public String getAuthTelephone() {
        return authTelephone;
    }

    public String getLastSessionDate() {
        return lastSessionDate;
    }

    public String getInn() {
        return inn;
    }

    public ClientsSettings getClientsSettings() {
        return clientsSettings;
    }

    public String getPassportSeries() {
        return passportSeries;
    }

    public String getPassportNumber() {
        return passportNumber;
    }

    public Boolean getShowConsentBottomSheet() {
        return showConsentBottomSheet;
    }

    public Boolean getShowConsentBottomSheetAdvert() {
        return showConsentBottomSheetAdvert;
    }

    public String getWebChatHash() {
        return webChatHash;
    }

    public Boolean getHasQuestions() {
        return hasQuestions;
    }

    public Boolean getIsResident() {
        return isResident;
    }

    public Boolean getShowConfirmInfoLimit() {
        return showConfirmInfoLimit;
    }

    public Boolean getDisplayBrokerageProducts() {
        return displayBrokerageProducts;
    }

    public static class Branch {
        private Integer id;
        private String name;
        private String code;

        public Integer getId() {
            return id;
        }

        public String getName() {
            return name;
        }

        public String getCode() {
            return code;
        }
    }

    public static class ClientsSettings {
        private String inn;
        private Boolean smsAuthentication;
        private String greeting;
        private Boolean useNotActiveProducts;
        private Object opBegin;
        private Object opEnd;

        public String getInn() {
            return inn;
        }

        public Boolean getSmsAuthentication() {
            return smsAuthentication;
        }

        public String getGreeting() {
            return greeting;
        }

        public Boolean getUseNotActiveProducts() {
            return useNotActiveProducts;
        }

        public Object getOpBegin() {
            return opBegin;
        }

        public Object getOpEnd() {
            return opEnd;
        }
    }
}

package restServicesTest.pojo;

public class EsiaAuth {

    private String type;


    public EsiaAuth(String type) {
        this.type = type;
    }

    public String getType() {
        return type;
    }

    public static String extractQueryParam(String url, String paramName) {
        try {
            String query = new java.net.URI(url).getQuery();
            if (query == null) return null;

            for (String param : query.split("&")) {
                if (param.startsWith(paramName + "=")) {
                    return java.net.URLDecoder.decode(param.split("=")[1], "UTF-8");
                }
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
        return null;
    }
}

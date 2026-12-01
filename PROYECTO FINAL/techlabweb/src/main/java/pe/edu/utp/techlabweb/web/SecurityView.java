package pe.edu.utp.techlabweb.web;

import java.util.List;

public record SecurityView(
        boolean authenticated,
        String username,
        boolean admin,
        List<String> roleLabels
) {
    public static SecurityView anonymous() {
        return new SecurityView(false, "", false, List.of());
    }
}

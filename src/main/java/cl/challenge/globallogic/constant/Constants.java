package cl.challenge.globallogic.constant;


public class Constants {
    private Constants() {}

    public static final String PASSWORD_REGEX =
            "^(?=(?:[^A-Z]*[A-Z]){1}[^A-Z]*$)(?=(?:[^0-9]*[0-9]){2}[^0-9]*$)[a-zA-Z0-9]{8,12}$";
    public static final String EMAIL_ERRONEO = "Email erroneo";
    public static final String EMAIL_VACIO = "Email vacio";
    public static final String PASSWORD_ERRONEO = "Password erroneo";
    public static final String PASSWORD_VACIO = "Password vacio";
}

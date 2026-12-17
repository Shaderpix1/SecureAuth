package model;
// Diese Klasse repräsentiert einen Benutzer aus deiner Datenbank im Java-Code
public class User
{
    private int id;
    private String username;
    private String role; // "ADMIN oder "USER"
    private String passkeyPin; // Für die Passkey-Simulation

    public User(int id, String username, String role, String passkeyPin)
    {
        this.id = id;
        this.username = username;
        this.role = role;
        this.passkeyPin = passkeyPin;
    }
    // Getter-Methoden (wichtig für JavaFX TableView beim Admin Dash)
    public int getId() {return id;}
    public String getUsername() {return username;}
    public String getRole() { return role;}
    public String getPasskeyPin() {return passkeyPin;}

    public void setPasskeyPin(String passkeyPin) {
        this.passkeyPin = passkeyPin;
    }
}

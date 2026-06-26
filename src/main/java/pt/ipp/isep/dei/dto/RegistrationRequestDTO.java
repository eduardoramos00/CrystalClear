package pt.ipp.isep.dei.dto;

import pt.ipp.isep.dei.domain.enums.PoliticalRole;
import pt.ipp.isep.dei.domain.enums.UserRole;
import pt.ipp.isep.dei.domain.institution.Institution;

import java.time.LocalDate;

/**
 * Input carrier used by US01 (Submit a registration request) to move user data
 * from the UI to the controller and service. Holds the common attributes plus
 * the optional fields specific to each {@link UserRole} subtype.
 */
public class RegistrationRequestDTO {

    private String name;
    private String email;
    private String password;
    private UserRole role;
    private LocalDate mandateStartDate;

    // CITIZEN + POLITICAL_AGENT
    private String nationalIdNumber;
    // JOURNALIST
    private String pressCardNumber;
    // POLITICAL_AGENT
    private PoliticalRole politicalRole;
    private Institution electedAt;

    /**
     * Creates an empty DTO; fields are set through the dedicated setters.
     */
    public RegistrationRequestDTO() {
    }

    /**
     * @return applicant name.
     */
    public String getName() {
        return name;
    }

    /**
     * @param name applicant name.
     */
    public void setName(String name) {
        this.name = name;
    }

    /**
     * @return applicant email (also used as login).
     */
    public String getEmail() {
        return email;
    }

    /**
     * @param email applicant email.
     */
    public void setEmail(String email) {
        this.email = email;
    }

    /**
     * @return applicant password.
     */
    public String getPassword() {
        return password;
    }

    /**
     * @param password applicant password.
     */
    public void setPassword(String password) {
        this.password = password;
    }

    /**
     * @return role being requested.
     */
    public UserRole getRole() {
        return role;
    }

    /**
     * @param role role being requested.
     */
    public void setRole(UserRole role) {
        this.role = role;
    }

    /**
     * @return national identification number (citizens and political agents).
     */
    public String getNationalIdNumber() {
        return nationalIdNumber;
    }

    /**
     * @param nationalIdNumber national identification number.
     */
    public void setNationalIdNumber(String nationalIdNumber) {
        this.nationalIdNumber = nationalIdNumber;
    }

    /**
     * @return press card number (journalists only).
     */
    public String getPressCardNumber() {
        return pressCardNumber;
    }

    /**
     * @param pressCardNumber press card number.
     */
    public void setPressCardNumber(String pressCardNumber) {
        this.pressCardNumber = pressCardNumber;
    }

    /**
     * @return political role (political agents only).
     */
    public PoliticalRole getPoliticalRole() {
        return politicalRole;
    }

    /**
     * @param politicalRole political role.
     */
    public void setPoliticalRole(PoliticalRole politicalRole) {
        this.politicalRole = politicalRole;
    }

    /**
     * @return institution the agent is elected at (political agents only).
     */
    public Institution getElectedAt() {
        return electedAt;
    }

    /**
     * @param electedAt institution the agent is elected at.
     */
    public void setElectedAt(Institution electedAt) {
        this.electedAt = electedAt;
    }

    /**
     * @return mandateStartDate date on which the political agent begins their mandate.
     */
    public LocalDate getMandateStartDate() {
        return mandateStartDate;
    }

    /**
     * @param mandateStartDate date on which the political agent begins their mandate.
     */
    public void setMandateStartDate(LocalDate mandateStartDate) {
        this.mandateStartDate = mandateStartDate;
    }
}

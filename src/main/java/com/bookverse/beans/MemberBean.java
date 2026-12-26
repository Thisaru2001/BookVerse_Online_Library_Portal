package com.bookverse.beans;

import com.bookverse.model.UserRole;
import com.bookverse.util.ValidationErrors;

import java.io.Serializable;
import java.time.LocalDateTime;
import java.util.Map;
import java.util.regex.Pattern;

/**
 * A registered user of the portal: a library member or an administrator.
 *
 * <p>Do not fill this bean from a request with {@code <jsp:setProperty property="*"/>}:
 * a visitor could then choose their own {@code role}.
 */
public class MemberBean implements Serializable {

    private static final long serialVersionUID = 1L;

    private static final Pattern EMAIL = Pattern.compile("[^@\\s]+@[^@\\s.]+(\\.[^@\\s.]+)+");
    private static final Pattern LETTER = Pattern.compile("\\p{L}");
    /** 7 to 15 digits, optionally with a plus sign, spaces, brackets and hyphens. */
    private static final Pattern PHONE = Pattern.compile("(?=(\\D*\\d){7,15}\\D*$)\\+?[0-9 ()-]{7,20}");

    private int id;
    private String fullName;
    private String email;
    private String passwordHash;
    private String phone;
    private String address;
    private String role;
    private boolean active;
    private LocalDateTime createdAt;

    /** Creates an empty bean with the least privileged role, {@link UserRole#MEMBER}. */
    public MemberBean() {
        role = UserRole.MEMBER.name();
    }

    /** Returns the database id, or 0 if the member is not saved yet. */
    public int getId() {
        return id;
    }

    public void setId(int id) {
        this.id = id;
    }

    /** Returns the full name. */
    public String getFullName() {
        return fullName;
    }

    public void setFullName(String fullName) {
        this.fullName = fullName;
    }

    /** Returns the email address, which identifies the member at login. */
    public String getEmail() {
        return email;
    }

    public void setEmail(String email) {
        this.email = email;
    }

    /** Returns the hash of the password; never the password itself. */
    public String getPasswordHash() {
        return passwordHash;
    }

    public void setPasswordHash(String passwordHash) {
        this.passwordHash = passwordHash;
    }

    /** Returns the phone number, if given. */
    public String getPhone() {
        return phone;
    }

    public void setPhone(String phone) {
        this.phone = phone;
    }

    /** Returns the postal address, if given. */
    public String getAddress() {
        return address;
    }

    public void setAddress(String address) {
        this.address = address;
    }

    /** Returns the name of a {@link UserRole}. */
    public String getRole() {
        return role;
    }

    public void setRole(String role) {
        this.role = role;
    }

    /** Returns whether the member may log in. */
    public boolean isActive() {
        return active;
    }

    public void setActive(boolean active) {
        this.active = active;
    }

    /** Returns when the account was created. */
    public LocalDateTime getCreatedAt() {
        return createdAt;
    }

    public void setCreatedAt(LocalDateTime createdAt) {
        this.createdAt = createdAt;
    }

    /**
     * Checks the required fields, the contact details and the role.
     *
     * @return messages by property name; empty if the bean is valid
     */
    public Map<String, String> validate() {
        ValidationErrors errors = new ValidationErrors();
        errors.requireText("fullName", fullName);
        errors.check("fullName", fullName == null || LETTER.matcher(fullName).find(),
                "must contain letters");
        errors.requireText("email", email);
        errors.check("email", email == null || EMAIL.matcher(email).matches(),
                "must be a valid email address");
        errors.requireText("passwordHash", passwordHash);
        errors.check("phone", phone == null || phone.isBlank() || PHONE.matcher(phone).matches(),
                "must be a valid phone number");
        errors.requireConstant("role", role, UserRole.class);
        errors.maxLength("fullName", fullName, 100);
        errors.maxLength("email", email, 254);
        errors.maxLength("address", address, 255);
        return errors.asMap();
    }

    /** Saved records are equal when their ids match; an unsaved one equals only itself. */
    @Override
    public boolean equals(Object other) {
        return this == other
                || other instanceof MemberBean that && id != 0 && id == that.id;
    }

    @Override
    public int hashCode() {
        return Integer.hashCode(id);
    }

    /** Leaves out the password hash and the contact details, so that logs cannot leak them. */
    @Override
    public String toString() {
        return "MemberBean{id=" + id + ", fullName='" + fullName + "', role=" + role
                + ", active=" + active + ", createdAt=" + createdAt + '}';
    }
}

package common.model;

import java.io.Serializable;

/**
 * Represents a system user.
 */
public class Usuario implements Serializable {

    private static final long serialVersionUID = 1L;

    private String id;
    private String name;
    private String password;
    private Role role;

    /**
     * Available roles in the system.
     */
    public enum Role {
        ADMIN, USER
    }

    public Usuario(String id, String name, String password, Role role) {
        this.id = id;
        this.name = name;
        this.password = password;
        this.role = role;
    }

    public String getId() {
        return id;
    }

    public String getName() {
        return name;
    }

    public String getPassword() {
        return password;
    }

    public Role getRole() {
        return role;
    }

    public void setName(String name) {
        this.name = name;
    }

    public void setPassword(String password) {
        this.password = password;
    }

    public void setRole(Role role) {
        this.role = role;
    }

    @Override
    public String toString() {
        return "Usuario{id='" + id + "', name='" + name + "', role=" + role + "}";
    }
}

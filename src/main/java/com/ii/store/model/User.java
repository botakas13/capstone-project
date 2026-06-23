package com.ii.store.model;

/**
 * Domain entity representing a user in the system with Builder pattern support.
 */
public class User {
    private Long id;
    private String userName;
    private String email;
    private String password;
    private Role role;
    private boolean active;
    private String language;

    public User() {
    }

    private User(final Builder builder) {
        this.id = builder.id;
        this.userName = builder.userName;
        this.email = builder.email;
        this.password = builder.password;
        this.role = builder.role;
        this.active = builder.active; //????
        this.language = builder.language; //????
    }

    /**
     * Static Builder class for User entity.
     */
    public static class Builder { //СТАТИЧЕСКИЙ КЛАСС СТРОИТЕЛЯ
        private Long id;
        private String userName;
        private String email;
        private String password;
        private Role role = Role.CUSTOMER; // по умолчанию для всех новых пользователей
        private boolean active = true;
        private String language = "en";


        public Builder id(final Long id) {
            this.id = id;
            return this;
        }

        public Builder userName(final String userName) {
            this.userName = userName;
            return this;
        }

        public Builder email(final String email) {
            this.email = email;
            return this;
        }

        public Builder password(final String password) {
            this.password = password;
            return this;
        }

        public Builder role(final Role role) {
            this.role = role;
            return this;
        }

        public Builder active(final boolean active) {
            this.active = active;
            return this;
        }

        public Builder language(String language) {
            this.language = language;
            return this;
        }

        public User build() { // Финальный метод, который возвращает собранный объект Product
            return new User(this);
        }
    }

    public Long getId() {
        return id;
    }

    public void setId(final Long id) {
        this.id = id;
    }

    public String getUserName() {
        return userName;
    }

    public void setUserName(final String userName) {
        this.userName = userName;
    }

    public String getEmail() {
        return email;
    }

    public void setEmail(final String email) {
        this.email = email;
    }

    public String getPassword() {
        return password;
    }

    public void setPassword(final String password) {
        this.password = password;
    }

    public Role getRole() {
        return role;
    }

    public void setRole(final Role role) {
        this.role = role;
    }

    public boolean isActive() {
        return active;
    }

    public void setActive(boolean active) {
        this.active = active;
    }

    public String getLanguage() {
        return language;
    }

    public void setLanguage(final String language) {
        this.language = language;
    }
}

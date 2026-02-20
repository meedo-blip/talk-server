package me.abdulhamid.talk.model;

public class Session {
    public String token;
    public User user;
    public String expires;

    public Session(String token, User user, String expires) {
        this.token = token;
        this.user = user;
        this.expires = expires;
    }

    public Session() {}
}

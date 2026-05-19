package com.example.medicalstore.user;

public abstract class User {

    private String userId;
    private String name;
    private String email;
    private String password;
    private int age;
    private String address;
    private String disabilities;
    private String chronicIllnesses;

    public User(String userId, String name, String email, String password,
                int age, String address, String disabilities, String chronicIllnesses) {
        this.userId          = userId;
        this.name            = name;
        this.email           = email;
        this.password        = password;
        this.age             = age;
        this.address         = address;
        this.disabilities    = disabilities;
        this.chronicIllnesses = chronicIllnesses;
    }

    public String getUserId()          { return userId; }
    public String getName()            { return name; }
    public String getEmail()           { return email; }
    public String getPassword()        { return password; }
    public int getAge()                { return age; }
    public String getAddress()         { return address; }
    public String getDisabilities()    { return disabilities; }
    public String getChronicIllnesses(){ return chronicIllnesses; }

    public void setName(String name)                       { this.name = name; }
    public void setEmail(String email)                     { this.email = email; }
    public void setPassword(String password)               { this.password = password; }
    public void setAge(int age)                            { this.age = age; }
    public void setAddress(String address)                 { this.address = address; }
    public void setDisabilities(String disabilities)       { this.disabilities = disabilities; }
    public void setChronicIllnesses(String chronicIllnesses){ this.chronicIllnesses = chronicIllnesses; }

    public abstract String getRole();

    public String toFileString() {
        return userId + "|" + name + "|" + email + "|" + password + "|"
                + age + "|" + address + "|" + disabilities + "|"
                + chronicIllnesses + "|" + getRole();
    }

    public static User fromFileString(String line) {
        String[] p = line.split("\\|", 9);
        int age = 0;
        try { age = Integer.parseInt(p[4].trim()); } catch (Exception e) {}
        if (p[8].trim().equals("ADMIN")) {
            final int finalAge = age;
            return new Customer(p[0], p[1], p[2], p[3],
                    finalAge, p[5], p[6], p[7]) {
                @Override
                public String getRole() { return "ADMIN"; }
            };
        }
        return new Customer(p[0], p[1], p[2], p[3], age, p[5], p[6], p[7]);
    }
}
package org.example;

import java.util.ArrayList;
import java.util.List;

public class Users {
    private static List<Users> usersList = new ArrayList<>();

    private String id;
    private String name;
    private String email;
    private String password;
    private String role;


    public Users(
            String name,
            String email,
            String password,
            String role
    ) {

        this.name = name;
        this.email = email;
        this.password = password;
        this.role = role;
    }

    public String getName (){
      return this.name;
    };

    public String getEmail(){
        return this.email;
    };


    public String getRole(){
        return role;
    }

    public void store() throws Exception {
        if (this.name.length() <= 4) {
            throw new Exception("name is invalid");
        }
        if (this.email.length() <= 4) {
            throw new Exception("email is invalid");
        }
        if (this.password.length() <= 5) {
            throw new Exception("password is invalid");
        }
//        if (this.role == "admin" || this.role == "user") {
//            throw new Exception("role is invalid");
//        }

        usersList.add(this);

    }

    public void updateName(String name)throws Exception{
        if(this.name.length() <=4 ){
            throw new Exception("name invalid");
        }

        this.name = name;
    }

    public void updateEmail(String email)throws Exception{
        if(this.email.length() <= 3 ){
            throw new Exception("name invalid");
        }

        this.email = email;
    }

    public boolean canPermission(String role) {
        return role == "admin";
    }

    public static List<Users> findAll(){
        return usersList;
    }

    public static Users login(String email, String password)throws Exception{

        for(Users user: usersList){
            if(user.email.equalsIgnoreCase(email) && user.password.equals(password)){
                return user;
            }
        }

        throw new Exception("credentials invalid");
    }
}

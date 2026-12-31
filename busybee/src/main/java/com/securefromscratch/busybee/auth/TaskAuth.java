package com.securefromscratch.busybee.auth;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collection;
import java.util.List;

import org.springframework.security.core.GrantedAuthority;

import com.securefromscratch.busybee.controllers.TaskOut;

public class TaskAuth {
    public static boolean UserAllowedToViewTask(TaskOut t, String username) {
        //Check if the username or task is null or if the username is blank. If returned false,the user is not allowed to view the task.
        if (username == null || t == null || username.isBlank()) {//
            return false;
        }
       return t.createdBy().equals(username) || Arrays.stream(t.responsibilityOf()).anyMatch((String responsible) -> username.equals(responsible));
    }

    // This method checks if the user has any of the specified roles. 
    // It takes a collection of GrantedAuthority objects (which represent the user's roles) and an array of role names to check against. 
    // If the user has at least one of the specified roles, it returns true; otherwise, it returns false.
    public static boolean ContainsRole(Collection<? extends GrantedAuthority> authorities, String[] roles) {
        List<String> prefixedRoles = new ArrayList<>(roles.length);
        for(String r : roles){
            prefixedRoles.add(r);
        }
        for(GrantedAuthority a : authorities) {
            if(prefixedRoles.contains(a.getAuthority())) {
                return true;
            }
        }
        return false;
    }
}
package com.streamingplatform;

import org.neo4j.driver.AuthTokens;
import org.neo4j.driver.Driver;
import org.neo4j.driver.GraphDatabase;
import org.neo4j.driver.Session;
import org.neo4j.driver.Result;
import org.neo4j.driver.exceptions.AuthenticationException;

public class TestNeo4j {
    public static void main(String[] args) {
        String uri = "bolt://localhost:7687";
        String user = "neo4j";
        String[] passwords = {"password", "neo4j", "123456", "ALAA2004@"};

        System.out.println("Testing passwords for " + uri + " as user '" + user + "'");

        for (String password : passwords) {
            System.out.print("Testing password: '" + password + "' ... ");
            
            try (Driver driver = GraphDatabase.driver(uri, AuthTokens.basic(user, password))) {
                driver.verifyConnectivity();
                System.out.println("SUCCESS! Connectivity verified.");
                
                // If we get here, the password is correct
                System.out.println("\n*** FOUND CORRECT PASSWORD: " + password + " ***");
                return; // Exit after finding the correct one
                
            } catch (AuthenticationException e) {
                System.out.println("Failed (Authentication Error)");
            } catch (Exception e) {
                System.out.println("Failed (" + e.getClass().getSimpleName() + ": " + e.getMessage() + ")");
            }
        }
        
        System.out.println("\nAll passwords failed.");
    }
}

package dev_joemoser.backend.config;

import java.util.Arrays;
import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.core.env.Environment;
import org.springframework.stereotype.Service;

@Service
public class EnvironmentService
{
    private Environment env;

    @Autowired
    public EnvironmentService(Environment env)
    {
        this.env = env;
    }

    public String getVariable(String key)
    {
        return env.getProperty(key);
    }

    public Boolean getBooleanVariable(String key)
    {
        String result = env.getProperty(key);
        if(result == null) return null;

        return switch (result.toLowerCase()) {
            case "true" -> true;
            case "false" -> false;
            default -> null;
        };
    }

    public Integer getIntegerVariable(String key)
    {
        try
        {
            return Integer.valueOf(env.getProperty(key));
        }
        catch(NumberFormatException e)
        {
            System.out.println("Error: Environment variable " + key + ":" + env.getProperty(key) + " cannot be parsed to an Integer.");
            return null;
        }
    }

    public List<String> getVariableList(String key)
    {
        String commaSeparatedList = env.getProperty(key);
        if(commaSeparatedList == null) return null;
        return Arrays.asList(commaSeparatedList.split(","));
    }
}

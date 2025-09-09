import React, { createContext, useState, useEffect } from "react";
import api from "../api/api";

export const AuthContext = createContext();

export default function AuthProvider({ children })
{
    const [ isLoggedIn, setIsLoggedIn ] = useState(false);
    const [ loggedInUsername, setLoggedInUsername ] = useState("");
    const [ refreshKey, setRefreshKey ] = useState(0);

    useEffect(() => {
        const checkAuth = async () => {
            try
            {
                const response = await api.get("/me");
                setIsLoggedIn(true);
                setLoggedInUsername(response.data.username);
            }
            catch
            {
                setIsLoggedIn(false);
                setLoggedInUsername("");
            }
        };
        checkAuth();
    }, [refreshKey]);

    const login = () => setIsLoggedIn(true);
    const logout = () => setIsLoggedIn(false);
    const update = () => setRefreshKey(i => i + 1);

    return (
        <AuthContext.Provider value={{ isLoggedIn, login, logout, loggedInUsername, update }}>
            {children}
        </AuthContext.Provider>
    )
}
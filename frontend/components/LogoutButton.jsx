import React, { useContext } from "react";
import api from "../api/api";
import { AuthContext } from "../auth/AuthContext";
import { useNavigate } from "react-router-dom";

export default function LogoutButton()
{
    const { logout, update } = useContext(AuthContext);
    const navigate = useNavigate();

    const handleLogout = async () => {
        try
        {
            await api.post("/logout");
            logout();
            update();
            navigate("/");
        }
        catch (err)
        {
            console.log(err);
        }
    }

    return <button onClick={handleLogout}>Logout</button>
}
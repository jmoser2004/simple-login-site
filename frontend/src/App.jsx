import React, { useContext } from "react";
import { Route, Routes, Link } from "react-router-dom";
import Login from "../components/Login";
import Register from "../components/Register";
import LogoutButton from "../components/LogoutButton";
import { AuthContext } from "../auth/AuthContext";
import "./App.css";

function Home()
{
  return (
    <h2>This is the homepage</h2>
  )
}

function App()
{
  const { isLoggedIn, loggedInUsername } = useContext(AuthContext);

  return (
    <div className="app-container">
      <div className="page-card">
        <nav>
          <Link to="/">Home </Link>
          <Link to="/login">Login </Link>
          <Link to="/register">Register</Link>
          {isLoggedIn &&
            <div className="flex">
              <h3>Username: {loggedInUsername}</h3>
              <LogoutButton />
            </div>}
        </nav>
        <hr />
        <Routes>
          <Route path="/" element={<Home />} />
          <Route path="/login" element={<Login />} />
          <Route path="/register" element={<Register />} />
        </Routes>
      </div>
    </div>
  )
}

export default App;
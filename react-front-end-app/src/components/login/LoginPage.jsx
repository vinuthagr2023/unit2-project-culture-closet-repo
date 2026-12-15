import { useState } from "react";
import { Link, useNavigate } from "react-router-dom";
import "./LoginPage.css";
import FormInput from "../forminput/FormInput";
import Button from "../button/Button";

function LoginPage({ onLogin }) {
    const [formData, setFormData] = useState({
        email: "",
        password: "",
    });
    const [errorMessage, setErrorMessage] = useState("");
    const navigate = useNavigate();

   // Update form data whenever the user changes an input.
    const handleChange = (e) => {
        const { name, value } = e.target;
        setFormData((prevData) => ({
            ...prevData,
            [name]: value,
        }));
    };

    // Validate login details and authenticate the user with the backend.
    const handleLoginClick = async (e) => {
        e.preventDefault();
        setErrorMessage("");
        const email = formData.email.trim();
        const password = formData.password.trim();

       // Check that the email follows a valid email format.
        const emailPattern = /^[^\s@]+@[^\s@]+\.[^\s@]+$/;
        if (!emailPattern.test(email)) {
            setErrorMessage("Please enter a valid email address.");
            return;
        }

        if (!password || password.length < 6) {
            setErrorMessage("Password must be at least 6 characters long.");
            return;
        }
        // Send the login credentials to the backend for authentication.
        try {
            const response = await fetch("http://localhost:8080/users/login",
                {
                    method: "POST",
                    headers: {
                        "Content-Type": "application/json",
                    },
                    body: JSON.stringify({ email, password }),
                });

            const responseText = await response.text();

            let responseData = {};

            try {
                responseData = responseText ? JSON.parse(responseText) : {};
            } catch {
                responseData = { message: responseText };
            }

            if (!response.ok) {
                setErrorMessage("Invalid email or password.");
                return;
            }

            // Send the logged-in user details to App.jsx
            if (typeof onLogin === "function") {
                onLogin(responseData);
            }

            navigate("/", {
                state: { loginSuccess: "Logged in successfully! Welcome back." }
            });
        } catch (error) {
            console.error("Login error:", error);
            setErrorMessage("Unable to connect to the server. Please try again later.");
        }
    };


    return (
        <div className="login-container">
            <h2> User Login </h2>
            <form onSubmit={handleLoginClick}>
                {errorMessage && (
                    <p className="error-message">
                        {errorMessage}
                    </p>
                )}
                <FormInput
                    label="Email:"
                    type="email"
                    name="email"
                    value={formData.email}
                    onChange={handleChange}
                    placeholder="Enter your email"
                    title="example: name@example.com"
                    required
                />

                <FormInput
                    label="Password:"
                    type="password"
                    name="password"
                    value={formData.password}
                    onChange={handleChange}
                    placeholder="Enter your password"
                    required
                />
                <Button type="submit" className="Dlogin-button" >
                    Login
                </Button>
                <p>
                    Don't have an account? <Link to="/register">Sign Up</Link>
                </p>

            </form>
        </div>
    );
}

export default LoginPage;
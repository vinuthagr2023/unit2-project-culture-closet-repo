import { useState } from "react";
import { Link,useNavigate } from "react-router-dom";
import "./LoginPage.css";

function LoginPage({ onLogin }) {
    // const [usernameInput,setUsernameInput] = useState("");
    const [formData, setFormData] = useState({
        email: "",
        password: "",
    });
    const navigate = useNavigate();

    const handleChange = (e) => {
        const { name, value } = e.target;
        setFormData((prevData) => ({
            ...prevData,
            [name]: value,
        }));
    };

    const handleLoginClick = (e) => {
        e.preventDefault();
        const email = formData.email.trim();
        const password = formData.password.trim();

        const emailPattern = /^[^\s@]+@[^\s@]+\.[^\s@]+$/;
        if (!emailPattern.test(email)) {
            alert("Please enter a valid email address containing '@' and a domain (e.g. name@example.com).");
            return;
        }

           // Username Validation: Check if empty or too short
        if (password.length < 6) {
            alert("Please enter a valid password (at least 6 characters long).");
            return;
        }

        if (!password || !email) {
            alert("Please fill out both Email and password !");
            return;
        }
        // Pass validated name to parent state
        if (typeof onLogin === "function") {
            onLogin({ email, password });
        }
        navigate("/");
    };


    return (
        <div className="login-container">
            <h2> User Login </h2>
            <form onSubmit={handleLoginClick}>
                <label> Email:
                    <input type="email" name="email" value={formData.email} onChange={handleChange}
                        placeholder="Enter your email" title="example: name@example.com"
                        required />
                </label><br />

                <label> password:
                    <input type="password" name="password" value={formData.password} onChange={handleChange}
                        placeholder="Enter your password"
                        required />
                </label><br />

                <button type="submit" className="Dlogin-button">
                    Login
                </button>
                <p>
                    Don't have an account? <Link to="/register">Sign Up</Link>
                </p>

            </form>
        </div>
    );
}

export default LoginPage;
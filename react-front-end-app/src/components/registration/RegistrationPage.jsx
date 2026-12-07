import { useState } from "react";
import { useNavigate, Link } from "react-router-dom";
import "./RegistrationPage.css";

function RegistrationPage({ onRegister }) {
    const [formData, setFormData] = useState({
        fullName: "",
        email: "",
        phoneNo: "",
        password: "",
    });

    const handleChange = (e) => {
        const { name, value } = e.target;

        setFormData((prevData) => ({
            ...prevData,
            [name]: value,
        }));
    };

    const navigate = useNavigate();

    const handleRegister = (e) => {
        e.preventDefault();

        const fullName = formData.fullName.trim();
        const email = formData.email.trim();
        const phoneNo = formData.phoneNo.trim();
        const password = formData.password;

        // Validate full name
        if (!fullName) {
            alert("Please enter your full name.");
            return;
        }

        // Validate phone number
        if (!/^\d{10}$/.test(phoneNo)) {
            alert("Phone number must contain exactly 10 digits.");
            return;
        }

        if (password.length < 6 || password.length > 15) {
            alert("Password must be between 6 and 15 characters.");
            return;
        }
        const userData = {
            name: fullName,
            email: email,
            phoneNo: phoneNo,
            password: password,
        };

        if (typeof onRegister === "function") {
            onRegister(userData);
        }

        alert("Registration successful! Welcome to Cultural Closet!");

        navigate("/");
    };
    return (
        <div className="registration-container">
            <h2>Create Your Account</h2>

            <form onSubmit={handleRegister}>
                <label>
                    Full Name:
                    <input
                        type="text"
                        name="fullName"
                        value={formData.fullName}
                        onChange={handleChange}
                        placeholder="Enter your full name"
                        required
                    />
                </label>
                <label>
                    Email:
                    <input
                        type="email"
                        name="email"
                        value={formData.email}
                        onChange={handleChange}
                        placeholder="Enter your email"
                        required
                    />
                </label>

                <label>
                    Phone Number:
                    <input
                        type="tel"
                        name="phoneNo"
                        value={formData.phoneNo}

                        onChange={(e) => {
                            const value = e.target.value;

                            if (/^\d{0,10}$/.test(value)) {
                                handleChange(e);
                            }
                        }}

                        placeholder="Enter your phone number"
                        maxLength={10}
                        pattern="[0-9]{10}"
                        title="Please enter 10 digit phone no"
                        required
                    />
                </label>

                <label>
                    Password:
                    <input
                        type="password"
                        name="password"
                        value={formData.password}
                        onChange={handleChange}
                        placeholder="Create a password"
                        minLength={6}
                        maxLength={15}
                        required
                    />
                </label>

                <button type="submit" className="register-button">
                    Sign Up
                </button>
            </form>

            <p>
                Already have an account?{" "}
                <Link to="/login">Login</Link>
            </p>
        </div>
    );


}
export default RegistrationPage;
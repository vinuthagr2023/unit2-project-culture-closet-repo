import { useState, useEffect, useRef } from 'react'
import { Routes, Route, Navigate, useNavigate, useLocation } from 'react-router-dom'
import './App.css'
import LandingPage from './components/landingpage/LandingPage'
import LoginPage from './components/login/LoginPage'
import RegistrationPage from './components/registration/RegistrationPage'
import AboutPage from './components/about/AboutPage'
import RecentDresses from './components/recentdresses/RecentDresses'
import AddDress from './components/adddress/AddDress'
import BrowseDresses from './components/browsedress/BrowseDresses'
//import initialDressList from './data/mockData'
import Header from './components/header/Header'
import MyRequests from './components/myrequest/MyRequests'
import Footer from './components/footer/Footer'
import WishList from "./components/wishlist/WishList";




function App() {
  const [dressList, setDressList] = useState([]);
  const [user, setUser] = useState(null); // tracks logged in username
  const [requestedDresses, setRequestedDresses] = useState([]);

  const [requestError, setRequestError] = useState("");
  const [wishlistIds, setWishlistIds] = useState([]);

  useEffect(() => {
    const fetchDresses = async () => {
      try {
        const donationResponse = await fetch("http://localhost:8080/donations");

        if (!donationResponse.ok) {
          throw new Error("Failed to fetch donations");
        }

        const donations = await donationResponse.json();

        // Fetch donation requests
        const requestResponse = await fetch("http://localhost:8080/requests");

        if (!requestResponse.ok) {
          throw new Error("Failed to fetch requests");
        }

        const requests = await requestResponse.json();

        // Format donations using their actual request status
        const formattedDresses = donations.map((dress) => {
          const dressRequests = requests
            .filter(
              (request) =>
                String(request.donationId) === String(dress.id) &&
                (request.status === "PENDING" ||
                  request.status === "ACCEPTED")
            )
            .sort(
              (a, b) =>
                new Date(b.requestDate) - new Date(a.requestDate)
            );

          // Get the latest request
          const latestRequest = dressRequests[0];

          return {
            ...dress,
            traditionStyle: dress.cultureTradition,
            donor: dress.donor?.fullName || "Unknown",
            donorId: dress.donor?.id,

            isRequested: latestRequest?.status === "PENDING",
            isClaimed: latestRequest?.status === "ACCEPTED",

            status: latestRequest?.status ||
              (dress.available ? "Available" : "Not Available")
          };
        });

        setDressList(formattedDresses);

      } catch (error) {
        console.error("Error fetching donations:", error);
      }
    };

    fetchDresses();
  }, []);

  useEffect(() => {
    setRequestError(null);
  }, [user?.id]);

  const navigate = useNavigate();
  const location = useLocation();

  const hasCheckedInitialRoute = useRef(false);

  // Redirect to home whenever the React app starts or reopens.
  useEffect(() => {
    if (hasCheckedInitialRoute.current) {
      return;
    }

    hasCheckedInitialRoute.current = true;

    if (location.pathname !== "/") {
      navigate("/", { replace: true });
    }
  }, [location.pathname, navigate]);

  const handleLogin = (userData) => {
    setUser(userData);
  };

  const isLoggedIn = Boolean(user);
  console.log("Current logged-in user:", user);

  const handleLogout = () => {
    setUser(null);
    setRequestedDresses([]);
    navigate("/");
  };
  const handleAddDress = (newDress) => {
    const dressWithDonor = {
      ...newDress,
      donor: user?.fullName, // <-- Ensures the current user owns it!
      donorId: user?.id,
      isRequested: false
    };

    setDressList((prevList) => [dressWithDonor, ...prevList]);
  };

  // Handler function to create a donation request

  const handleRequestDress = async (dressId, currentUser) => {
    try {
      setRequestError(null);

      if (!currentUser) {
        return false;
      }

      const selectedDress = dressList.find(
        (dress) => String(dress.id) === String(dressId)
      );

      // Prevent users from requesting their own donations
      if (String(selectedDress?.donorId) === String(currentUser.id)) {
        setRequestError({
          dressId: dressId,
          message: "You cannot request your own donation. Please browse dresses donated by other users."
        });
        return false;
      }

      // Create donation request
      const response = await fetch("http://localhost:8080/requests", {
        method: "POST",
        headers: {
          "Content-Type": "application/json",
        },
        body: JSON.stringify({
          donationId: dressId,
          requesterId: currentUser.id,
          requesterNotes: "",
        }),
      });

      if (!response.ok) {
        const errorMessage = await response.text();
        throw new Error(errorMessage || "Unable to request this dress.");
      }

      const targetDress = dressList.find(
        (dress) => String(dress.id) === String(dressId)
      );

      setDressList((prevDresses) =>
        prevDresses.map((dress) =>
          String(dress.id) === String(dressId)
            ? {
              ...dress,
              isRequested: true,
              available: false,
              status: "Pending Pickup",
              requestedBy: currentUser.fullName,
            }
            : dress
        )
      );

      if (targetDress) {
        setRequestedDresses((prevRequests) => [
          ...prevRequests,
          {
            ...targetDress,
            status: "Pending Pickup",
            requestedBy: currentUser.fullName,
          },
        ]);
      }

      return true;

    } catch (error) {
      console.error("Error requesting dress:", error);

      setRequestError({
        dressId: dressId,
        message: error.message || "Unable to request this dress."
      });

      return false;
    }
  };




  const handleDeleteDress = async (idToDelete) => {
    console.log("Deleting donation ID:", idToDelete);
    try {
      const response = await fetch(
        `http://localhost:8080/donations/${idToDelete}`,
        {
          method: "DELETE"
        }
      );

    console.log("Delete response:", response.status, await response.text());
      if (!response.ok) {
        throw new Error("Failed to delete donation");
      }

      // Remove archived donation from the active donation list
      setDressList((prevList) =>
        prevList.filter(
          (dress) => String(dress.id) !== String(idToDelete)
        )
      );
    } catch (error) {
      console.error("Error deleting dress:", error);
      alert("Unable to delete dress. Please try again.");
    }
  };

  const handleUpdateDressStatus = (id, updates) => {
    setDressList((prevList) =>
      prevList.map((dress) =>
        String(dress.id) === String(id)
          ? { ...dress, ...updates }
          : dress
      )
    );
  };
  return (
    <div className='app-container'>
      <Header
        isLoggedIn={isLoggedIn}
        user={user}
        onLogout={handleLogout}
      />

      <main>
        <Routes>
          <Route path="/" element={<LandingPage isLoggedIn={isLoggedIn} username={user} />} />
          <Route path="/about" element={<AboutPage />} />
          <Route path="/login" element={isLoggedIn ? (
            <Navigate to="/" replace />
          ) : (
            <LoginPage onLogin={handleLogin} />
          )
          } />
          <Route
            path="/register"
            element={isLoggedIn ? (
              <Navigate to="/" replace />
            ) : (
              <RegistrationPage onRegister={handleLogin} />
            )}
          />
          <Route path='/recent-dresses' element={<RecentDresses dresses={dressList} />} />
          <Route
            path="/add-dress"
            element={isLoggedIn ? (
              <AddDress
                onAddDress={handleAddDress}
                user={user}
                onDeleteDress={handleDeleteDress}
                dresses={dressList}
                onUpdateDress={handleUpdateDressStatus}
              />
            ) : (
              <Navigate to="/" replace />
            )}
          />

          <Route path="/browse-dresses"
            element={
              <BrowseDresses
                dresses={dressList}
                user={user}
                requestedDresses={requestedDresses}
                onRequestDress={handleRequestDress}
                requestError={requestError}
                wishlistIds={wishlistIds}
                setWishlistIds={setWishlistIds}
              />} />
          <Route
            path="/my-requests"
            element={<MyRequests requestedDresses={requestedDresses} user={user} dresses={dressList} />}
          />
          <Route
            path="/my-requests"
            element={<MyRequests user={user} dresses={dressList} />}
          />
          <Route
            path="/wishlist"
            element={
              <WishList
                user={user}
                onRemoveWishlist={(donationId) =>
                  setWishlistIds((prev) =>
                    prev.filter((id) => String(id) !== String(donationId))
                  )
                }
              />}
          />

        </Routes>


      </main>

      <Footer />

    </div>

  )
}

export default App

import { Routes, Route, BrowserRouter } from "react-router-dom";
import HomePage from "../pages/Home/HomePage";
import GamePage from "../pages/Game/GamePage";
import SettingsPage from "../pages/Settings/SettingsPage";

const PageRouter: React.FC = () => {
    return (
        <BrowserRouter>
          <Routes>
            <Route path="/" element={<HomePage />} />
            <Route path="/game" element={<GamePage />} />
            <Route path="/settings" element={<SettingsPage />} />
          </Routes>
        </BrowserRouter>
    )
}

export default PageRouter;
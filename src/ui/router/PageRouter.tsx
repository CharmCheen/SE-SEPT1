import { Routes, Route, HashRouter } from "react-router-dom";
import HomePage from "../pages/Home/HomePage";
import GamePage from "../pages/Game/GamePage";
import SettingsPage from "../pages/Settings/SettingsPage";

const PageRouter: React.FC = () => {
    return (
        <HashRouter>
          <Routes>
            <Route path="/" element={<HomePage />} />
            <Route path="/game" element={<GamePage />} />
            <Route path="/settings" element={<SettingsPage />} />
          </Routes>
        </HashRouter>
    )
}

export default PageRouter;
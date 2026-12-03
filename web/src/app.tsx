import { lazy, Suspense, useRef } from "react";
import { HashRouter, Navigate, Route, Routes } from "react-router";
import { ViewerProvider } from "./data/viewer.tsx";
import { Shell } from "./components/Shell.tsx";
import { SignInGate } from "./components/SignIn.tsx";
import { WhoGate } from "./components/WhoGate.tsx";
import { WhosWatching } from "./components/WhosWatching.tsx";
import { Home } from "./pages/Home.tsx";
import { Browse } from "./pages/Browse.tsx";
import { Search } from "./pages/Search.tsx";
import { Settings } from "./pages/Settings.tsx";
import { TitlePage } from "./pages/TitlePage.tsx";

// Player code, hls.js included, loads only when a title is opened.
const PlayerPage = lazy(() => import("./player/PlayerPage.tsx"));

function Screens() {
  const main = useRef<HTMLElement>(null);
  return (
    <Shell mainRef={main}>
      <Routes>
        <Route path="/" element={<Home />} />
        <Route path="/title/:titleId" element={<TitlePage />} />
        <Route path="/title/:titleId/season/:seasonId" element={<TitlePage />} />
        <Route path="/watch/:titleId" element={<Suspense><PlayerPage /></Suspense>} />
        <Route path="/films" element={<Browse key="films" kind="films" />} />
        <Route path="/shows" element={<Browse key="shows" kind="shows" />} />
        <Route path="/search" element={<Search />} />
        <Route path="/settings/:group?" element={<Settings />} />
        <Route path="*" element={<Navigate to="/" replace />} />
      </Routes>
    </Shell>
  );
}

export function App() {
  return (
    <HashRouter>
      <ViewerProvider>
        <SignInGate>
          <WhoGate question={<WhosWatching />}>
            <Screens />
          </WhoGate>
        </SignInGate>
      </ViewerProvider>
    </HashRouter>
  );
}

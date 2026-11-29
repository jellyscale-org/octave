import { useRef } from "react";
import { HashRouter, Navigate, Route, Routes } from "react-router";
import { ViewerProvider } from "./data/viewer.tsx";
import { Shell } from "./components/Shell.tsx";
import { Home } from "./pages/Home.tsx";
import { Browse } from "./pages/Browse.tsx";
import { Placeholder } from "./pages/Placeholder.tsx";
import { TitlePage } from "./pages/TitlePage.tsx";

function Screens() {
  const main = useRef<HTMLElement>(null);
  return (
    <Shell mainRef={main}>
      <Routes>
        <Route path="/" element={<Home />} />
        <Route path="/title/:titleId" element={<TitlePage />} />
        <Route path="/title/:titleId/season/:seasonId" element={<TitlePage />} />
        <Route path="/watch/:titleId" element={<Placeholder heading="heading.playback" body="settings.playbackHelp" />} />
        <Route path="/films" element={<Browse key="films" kind="films" />} />
        <Route path="/shows" element={<Browse key="shows" kind="shows" />} />
        <Route path="/search" element={<Placeholder heading="nav.search" body="search.prompt" />} />
        <Route path="/settings" element={<Placeholder heading="heading.settings" />} />
        <Route path="*" element={<Navigate to="/" replace />} />
      </Routes>
    </Shell>
  );
}

export function App() {
  return (
    <HashRouter>
      <ViewerProvider>
        <Screens />
      </ViewerProvider>
    </HashRouter>
  );
}

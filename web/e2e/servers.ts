export const appAddress = "http://127.0.0.1:4173/";
export const prefixedAddress = "http://127.0.0.1:4174/some/prefix/";
export const releaseAddress = "http://127.0.0.1:4176/";
export const probeAddress = "http://127.0.0.1:4175/";
// The release build served by a local fake of jellyscale's web sign-in (e2e/fake/server.ts).
export const fakeServerAddress = "http://127.0.0.1:4177/";

// Most specs test pages, not the question: they run as a browser that goes straight to its one sample person.
// Specs about Who's watching? start from an empty browser, which is shared.
function goingStraight(address: string) {
  return {
    origin: new URL(address).origin,
    localStorage: [{ name: "octave.web.preferences", value: JSON.stringify({ goStraight: "robin", withOthers: false }) }],
  };
}

export const goesStraightToRobin = {
  cookies: [],
  origins: [goingStraight(appAddress), goingStraight(prefixedAddress)],
};

export const emptyBrowser = { cookies: [], origins: [] };

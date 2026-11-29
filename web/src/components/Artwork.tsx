interface ArtworkProps {
  seed: number;
  shape: "wide" | "poster";
}

export function Artwork({ seed, shape }: ArtworkProps) {
  const variant = seed % 6;
  const crop = shape === "poster" ? "xMidYMid slice" : "xMidYMid meet";
  return (
    <svg className={`art art--${variant} art--${shape}`} viewBox="0 0 320 180" preserveAspectRatio={crop} aria-hidden="true" focusable="false">
      <rect className="art__ground" width="320" height="180" />
      <circle className="art__sun" cx={92 + variant * 26} cy={66 - variant * 4} r={46} />
      <rect className="art__band" x="0" y={112 + variant * 3} width="320" height="68" />
      <rect className="art__bar" x={40 + variant * 18} y="0" width="18" height="180" />
      <rect className="art__bar" x={224 + variant * 9} y="0" width="10" height="180" />
      <path className="art__line" d={`M0 ${150 - variant * 6} L320 ${104 + variant * 5}`} />
    </svg>
  );
}

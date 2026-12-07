import type { ReactNode } from "react";
import type { DisplayTitle } from "../data/display.ts";
import { Picture } from "./Picture.tsx";
import { useStage, type StageForm } from "./stage/useStage.ts";

// What fills the stage, from the pictures the server lists, never from what loads, so nothing moves as they arrive.
function stageForm(title: DisplayTitle): StageForm {
  if (title.art?.wide) return "wide";
  if (title.art?.poster) return "poster";
  return "plain";
}

interface StageProps {
  title: DisplayTitle;
  // Something still to come could change the words' height: they are drawn, and focusable, but not yet shown.
  settling?: boolean;
  // The compact stage fills the window under the top bar, its words at most 36 rem wide.
  compact?: boolean;
  children: ReactNode;
}

// The stage a title's page and Home's lead share, edge to edge under the top bar: the title's wide picture behind the
// words, else its poster whole against the trailing edge, else its type card; the words at the foot on the leading side.
export function Stage({ title, settling = false, compact = false, children }: StageProps) {
  const form = stageForm(title);
  const { stage, body, scrim, picture } = useStage(form);
  const wide = title.art?.wide;
  return (
    <div className={`title-card title-card--${form}${compact ? " title-card--compact" : ""}`} ref={stage}>
      {form === "poster" ? (
        // The place, not the poster, sets the layout, so the poster arriving moves nothing.
        <div className="title-card__poster" aria-hidden="true"><Picture title={title} shape="poster" priority /></div>
      ) : (
        <div className="title-card__art" aria-hidden="true">
          {wide && <img className="title-card__picture" ref={picture} src={wide} alt="" width={1280} height={720} decoding="async" fetchPriority="high" />}
          {form === "plain" && <Picture title={title} shape="wide" initialOnly />}
        </div>
      )}
      <div className="title-card__scrim" ref={scrim} aria-hidden="true" />
      <div className="title-card__body" ref={body} data-settling={settling || undefined}>
        {children}
      </div>
    </div>
  );
}

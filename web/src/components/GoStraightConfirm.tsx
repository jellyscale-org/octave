import { useEffect, useRef } from "react";
import { isolate, type Profile } from "../data/people.ts";
import { words } from "../words.ts";

interface GoStraightConfirmProps {
  person: Profile;
  onCancel: () => void;
  onConfirm: () => void;
}

// Going straight shows history at once to anyone looking, so it always asks first, with Cancel focused.
export function GoStraightConfirm({ person, onCancel, onConfirm }: GoStraightConfirmProps) {
  const dialog = useRef<HTMLDialogElement>(null);
  const cancel = useRef<HTMLButtonElement>(null);
  const name = isolate(person.name);

  useEffect(() => {
    dialog.current?.showModal();
    cancel.current?.focus();
  }, []);

  // Closed first, so the page behind is no longer inert and focus can return to what opened it.
  function finish(then: () => void) {
    dialog.current?.close();
    then();
  }

  return (
    <dialog
      ref={dialog}
      className="sheet confirm"
      aria-labelledby="go-straight-title"
      aria-describedby="go-straight-body"
      onCancel={(event) => {
        event.preventDefault();
        finish(onCancel);
      }}
    >
      <h2 className="sheet__title" id="go-straight-title">{words["who.goStraightTitle"]({ name })}</h2>
      <div className="confirm__body" id="go-straight-body">
        <p>{words["who.goStraightBody"]({ name })}</p>
        <ul className="confirm__points">
          <li>{words["who.goStraightHide"]()}</li>
          <li>{words["who.goStraightAsk"]()}</li>
          <li>{words["who.goStraightOthers"]()}</li>
        </ul>
      </div>
      <div className="sheet__actions">
        <button className="button button--secondary" type="button" ref={cancel} onClick={() => finish(onCancel)}>
          {words["action.cancel"]()}
        </button>
        <button className="button button--primary" type="button" onClick={() => finish(onConfirm)}>
          {words["who.goStraight"]({ name })}
        </button>
      </div>
    </dialog>
  );
}

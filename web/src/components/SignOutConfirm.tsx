import { useEffect, useRef } from "react";
import { isolate, type Profile } from "../data/people.ts";
import { words } from "../words.ts";

interface SignOutConfirmProps {
  person: Profile;
  // On a browser that asks who's watching, anyone may be pressing: the question names the person.
  shared: boolean;
  onCancel: () => void;
  onConfirm: () => void;
}

// Signing out always asks first, with Cancel first and focused.
export function SignOutConfirm({ person, shared, onCancel, onConfirm }: SignOutConfirmProps) {
  const dialog = useRef<HTMLDialogElement>(null);
  const cancel = useRef<HTMLButtonElement>(null);
  const name = isolate(person.name);

  useEffect(() => {
    dialog.current?.showModal();
    cancel.current?.focus();
  }, []);

  function finish(then: () => void) {
    dialog.current?.close();
    then();
  }

  return (
    <dialog
      ref={dialog}
      className="sheet confirm"
      aria-labelledby="sign-out-title"
      aria-describedby={shared ? "sign-out-body" : undefined}
      onCancel={(event) => {
        event.preventDefault();
        finish(onCancel);
      }}
    >
      <h2 className="sheet__title" id="sign-out-title">
        {shared ? words["who.signOutTitle"]({ name }) : words["account.signOutTitleUnnamed"]()}
      </h2>
      {shared && (
        <div className="confirm__body" id="sign-out-body">
          <p>{words["who.signOutBodyOwnSignInUnnamed"]({ name })}</p>
        </div>
      )}
      <div className="sheet__actions">
        <button className="button button--secondary" type="button" ref={cancel} onClick={() => finish(onCancel)}>
          {words["action.cancel"]()}
        </button>
        <button className="button button--primary" type="button" onClick={() => finish(onConfirm)}>
          {words["action.signOut"]()}
        </button>
      </div>
    </dialog>
  );
}

// A test-only page, built apart from the app, so a release holds no debug page.
import { createRoot } from "react-dom/client";
import { Button, Label, ListBox, ListBoxItem, Popover, Select, SelectValue } from "react-aria-components";

function Probe() {
  return (
    <main>
      <Select>
        <Label>Language</Label>
        <Button>
          <SelectValue />
        </Button>
        <Popover>
          <ListBox>
            <ListBoxItem>English</ListBoxItem>
            <ListBoxItem>French</ListBoxItem>
          </ListBox>
        </Popover>
      </Select>
    </main>
  );
}

const container = document.getElementById("root");
if (!container) throw new Error("The probe page has no #root element");
createRoot(container).render(<Probe />);

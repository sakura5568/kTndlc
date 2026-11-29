# kTndlc 1.4.0 — Glass UI

- Reworked ClickGUI into the purple Glass-style layout from the supplied reference:
  header navigation, category sidebar, searchable module cards, selected-module details dock.
- Left-click toggles modules; right-click opens the existing real settings screen; middle-click starts keybind capture.
- Added module-card scrolling and search typing.
- HUD overlay retains its existing elements and anchor positions; only its panel palette was changed to purple glass.
- HUD editor, module settings, waypoint and account screens use the same purple palette.
- No blur shader or framebuffer blur is used; the world remains sharp behind a dim overlay.
- The CONFIGS header action saves the current configuration.

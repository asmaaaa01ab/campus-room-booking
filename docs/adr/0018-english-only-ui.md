# The interface is English only

Every label, message and validation error is in English, matching the brief, the glossary, the code and the existing templates. There is no language switch and no message-bundle layer.

Considered options: French only (rejected on the evidence available: the brief and the code are English, and nothing in them states that the campus works in French); bilingual through message bundles (rejected: double the user-facing text and a switch nobody asked for); English now with all text in bundles for a later French translation (rejected: paying most of the i18n cost for a translation that may never be requested). If the campus turns out to be French-speaking, this is a product decision to revisit, not a technical one.

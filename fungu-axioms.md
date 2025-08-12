# fungu axioms
Fungu is unopinionated - here's how it intends to stay that way.

## Formal Definition of Semantic Completeness
Let
- **F** be an API family operating over a conceptual domain **D**.
- **N** be the set of semantically plausible “near-neighbor” variants in **D** that a developer might reasonably expect.

Then **F** is semantically complete with respect to **N** IFF:
- ∀ *v* ∈ **N**:
  - *v* ∈ **F**
    or 
  - ∃ *j(v)*: a documented, explicit justification for excluding *v*
- Each justification *j(v)* must be
  - *explicit* (no hidden assumptions)
  - *context-sensitive* (grounded in **D** and **F**’s design intent)
  - *declaratively recorded* (in docs, metadata, or code annotations)

Any *v* ∉ **F** without a corresponding *j(v)* constitutes a semantic gap.

This axiom ensures that every plausible API variant is either provided or consciously and transparently withheld.

## On Enforcement and Ethics
The various interfaces document the behavioral contract expected of sane implementations.
However, enforcement is left to the discretion of implementations.

This reflects a belief that semantic clarity should not entail moral coercion. Sanity is available, not mandatory.

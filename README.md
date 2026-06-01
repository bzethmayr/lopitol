# Lopitol
###### Cures MUMPS.

An opinionated library for building cross-compatible Java healthcare applications.

## Patterns

### Adapter
Generalized Adapter pattern, e.g. `adaptTo( /* interface */ Class<?>)` and rel.

### Null-coalescence
`coalesce` first and higher-order functions and rel.

### Fields and field subsets as first-order objects
Allows copying values consistently and without boilerplate across disparate implementations.

### Declarative coverage matrix
Allows measuring the codebase adherence to the specification.


## Agentic development
Requires careful context control. The spec documents can overwhelm the model very easily.
The successful approach will leverage the declarative coverage features in both directions,
to allow using the spec as a datastore vs a blob.



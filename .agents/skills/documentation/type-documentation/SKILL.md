---
name: type-documentation
description: Use this skill to add documentation to kotlin type classes like `data class`, `enum class`, and `sealed class` under `src/main/kotlin` or `src/main/java`.`
---

# Type Documentation

Use this skill to add documentation to kotlin type classes like `data class`, `enum class`, and `sealed class` under `src/main/kotlin` or `src/main/java`.
Type classes are the classes which holds data and state of the system and are used to represent domain entities, value objects, and other data structures in the system.
It is important to document these type classes to provide clarity and understanding of their purpose, usage, and behavior in the system.

1. Use plain English to document the type class, use little and targeted technical terms.
2. Avoid using complex technical jargon or acronyms that may not be familiar to all readers.
3. Method documentation should tell the maintainer whats the intended use is and what does the code execution does.
4. Type documentation should tell what data it holds and whats the relevance of that data in the system, how it is used.

## What to document
- Document the purpose of the type class, its role in the system, and how it is used.
- Document the properties of the type class, explaining their meaning, constraints, and usage.
- Document any methods or functions defined in the type class, explaining their purpose, parameters, and return values.
- Document any nested classes or interfaces defined in the type class, explaining their purpose and usage.
- Document any annotations or metadata associated with the type class, explaining their purpose and usage.


## Documentation Requirements
- Use KDoc or Javadoc (///) style comments for documentation.
- For type itself add a brief summary of its purpose and role in the system usually 4-5 lines.
- For properties, add a brief summary of their meaning, constraints, and usage usually 1-2 lines.
- For methods or functions, add a brief summary of their purpose, parameters, and return values usually 5-9 lines (based on complexity).
- Apply same documentation style to nested classes or interfaces and annotations or metadata associated with the type class.
- It should document all the field and methods irrelevant of their visibility (public, private, protected, internal) and usage (used or unused).


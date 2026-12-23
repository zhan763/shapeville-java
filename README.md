# Shapeville

Shapeville is a Java Swing desktop application that helps primary-school children practise geometry through interactive, timed tasks. It was originally developed as a five-person university course project for **EBU4201 Introductory Java Programming (2024/25)**.

This repository is a cleaned portfolio copy of the coursework application. The original project folder is left untouched; this copy removes local IDE files and compiled artifacts, reorganizes the source into a standard Maven layout, and adds documentation for running the program.

## Features

- Main dashboard with KS1 and KS2 level selection, progress bar, total score and an **End session** summary.
- **KS1:** shape identification and angle-type identification tasks with attempt-based scoring.
- **KS2:** area calculation for common shapes and circle area/circumference calculations.
- **Bonus 1:** compound-shape area quiz with nine illustrated shapes, a five-minute timer, three attempts and 6/4/2 scoring.
- **Bonus 2:** sector area and arc-length calculation with eight parameter sets, two calculation modes (16 questions), three attempts, 6/4/2 scoring, formula feedback and Java2D sector drawing.
- Color-blind-friendly visual cues and feedback in the bonus modules.

## Tech stack

- Java 17+
- Swing and AWT for the GUI
- Java2D for custom shape and sector drawing
- Maven for compilation and packaging
- PNG image resources loaded from the classpath

## Run locally

Requirements: JDK 17 or later and Maven 3.9 or later.

```bash
mvn clean package
java -jar target/shapeville.jar
```

The application entry point is `shapeville.InitialInterface`.

## Project structure

```text
shapeville-java/
├── pom.xml
├── README.md
├── .gitignore
└── src/
    └── main/
        ├── java/
        │   └── shapeville/
        │       ├── InitialInterface.java
        │       ├── ShapeIdentification.java
        │       ├── ModifiedShapeville.java
        │       ├── Task3AreaCalculation.java
        │       ├── CircleCalculation.java
        │       ├── CompoundShape.java
        │       ├── CompoundShapeQuizPanel.java
        │       ├── ShapevilleApp.java
        │       └── SectorCalculation.java
        └── resources/
            └── images/
                └── shape1.png ... shape9.png
```

## My contributions

This was a five-person coursework team project. My contributions as the repository maintainer were:

- **Bonus 1 - Compound Shape Area Calculation:** participated in the compound-shape quiz implementation (`CompoundShape`, `CompoundShapeQuizPanel`, `ShapevilleApp`), including the illustrated question set, countdown, attempt tracking, scoring and answer feedback.
- **Bonus 2 - Sector of a Circle Calculations:** implemented `SectorCalculation`, covering sector area and arc length for eight parameter sets, attempt-based scoring, formula feedback and custom sector drawing.
- Connected the bonus modules with the shared main-interface score and task-progress flow.

The remaining modules were developed by other members of the coursework team. Student IDs and personal information from the original submission are intentionally not included in this repository.

## Packaging notes

- The original coursework snapshot used the default Java package and an IntelliJ-specific layout.
- This portfolio copy moves the classes into the `shapeville` package, stores images under `src/main/resources/images`, and builds with Maven.
- The placeholder IntelliJ `Main.java` from the original folder was not included.
- Some task classes retain standalone `main` methods from development; the supported application entry point is `shapeville.InitialInterface`.

## Known limitations

- This is a single-user desktop coursework application, not a production or multi-user system.
- The UI uses fixed-size Swing windows and local in-memory state.
- Automated tests are not included in the original coursework submission.

## License and reuse

No open-source license has been added because this is shared coursework. Add a license only after confirming the course policy and obtaining agreement from all contributors. Please do not submit this code as your own assessed work.

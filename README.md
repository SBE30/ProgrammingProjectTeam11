# ProgrammingProjectTeam11

## Run the application

From the project directory in Linux or WSL, run

```bash
./run.sh
```

The script requires JDK 21 or newer and the Linux JavaFX SDK in
`lib/javafx-sdk/lib`. On Windows, run it in WSL with WSLg enabled to display
the JavaFX window. In VS Code connected to WSL, **Ctrl+Shift+B** runs the same
script. The script compiles into a temporary directory and removes it on exit.

Press **F11** to toggle fullscreen and **Esc** to exit fullscreen. Window
controls are provided by the operating system.

## Grading and sample data

Sign in as `mona@uni.edu` with password `pass1` to open the instructor
dashboard. Select a course and use **Create Assessment** to enter a name,
type, weight and deadline. Select a student, assessment and letter grade,
then select **Save Grade**. You can revise a grade by selecting it again.

The overall grade is calculated from the weighted average of the assessment
grades entered so far. The original grade-point values are used to calculate
the weighted letter grade.
Click the Name column to sort students. **View Statistics** shows a
text histogram as well as the dashboard chart.

The first launch creates 10 students, 3 instructors and 3 courses without
predefined assessments. Instructors can create assessments from their dashboard. Assessment creation, removal and
grade changes are saved automatically to
`grading-system.csv` in the project folder when launched with `run.sh`.
When running from an IDE, the default location is the working directory.
The file is UTF-8 CSV and includes names, emails and plain-text passwords.
The `record_type` column identifies administrators, instructors, students,
courses, assessments, enrollments and assessment grades. Index columns link
related rows. The application rewrites the CSV after changes.


Sample instructor logins are `mona@uni.edu / pass1`, `omar@uni.edu / pass2`,
and `sara@uni.edu / pass3`. Sample students use their first and last names
separated by a dot at `@uni.edu`, with password `pass`.

To start over, back up and move the CSV before launching. Set the Java system
property `grading.data.path` to use a different CSV file.

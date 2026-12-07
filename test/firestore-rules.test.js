
const {
  initializeTestEnvironment,
  assertFails,
  assertSucceeds,
} = require("@firebase/rules-unit-testing");

const fs = require("fs");
const path = require("path");

let testEnv;

describe("Firestore Security Rules Tests", function () {
  this.timeout(30000);

  before(async function () {
    testEnv = await initializeTestEnvironment({
      projectId: "delhi-convent-academy",
      firestore: {
        host: "127.0.0.1",
        port: 8080,
        rules: fs.readFileSync(
          path.resolve(__dirname, "../firestore.rules"),
          "utf8"
        ),
      },
    });
  });

  after(async function () {
    if (testEnv) {
      await testEnv.cleanup();
    }
  });

  beforeEach(async function () {
    await testEnv.clearFirestore();

    await testEnv.withSecurityRulesDisabled(async (context) => {
      const db = context.firestore();

      // ADMIN PROFILE
      await db.collection("users").doc("admin_uid").set({
        uid: "admin_uid",
        username: "admin",
        role: "ADMIN",
        name: "School Admin",
      });

      // TEACHER WITH ONE SUBJECT
      await db.collection("users").doc("teacher_uid").set({
        uid: "teacher_uid",
        username: "teacher",
        role: "TEACHER",
        assignedClass: "Grade 10",
        assignedSubjects: ["Mathematics"],
        name: "Math Teacher",
      });

      // TEACHER WITH MULTIPLE SUBJECTS
      await db.collection("users").doc("multi_teacher_uid").set({
        uid: "multi_teacher_uid",
        username: "multi_teacher",
        role: "TEACHER",
        assignedClass: "Grade 10",
        assignedSubjects: [
          "Mathematics",
          "Science",
          "English",
        ],
        name: "Multi Subject Teacher",
      });

      // STUDENT 1
      await db.collection("users").doc("student1_uid").set({
        uid: "student1_uid",
        username: "student1",
        role: "STUDENT",
        studentId: 101,
        assignedClass: "Grade 10",
        name: "Aarav Sharma",
      });

      // STUDENT 2
      await db.collection("users").doc("student2_uid").set({
        uid: "student2_uid",
        username: "student2",
        role: "STUDENT",
        studentId: 102,
        assignedClass: "Grade 12",
        name: "Ananya Patel",
      });

      // STUDENT DIRECTORY
      await db.collection("students").doc("101").set({
        id: 101,
        name: "Aarav Sharma",
        className: "Grade 10",
        firebaseUid: "student1_uid",
        subjects: ["Mathematics", "Science"],
      });

      await db.collection("students").doc("102").set({
        id: 102,
        name: "Ananya Patel",
        className: "Grade 12",
        firebaseUid: "student2_uid",
        subjects: ["Mathematics"],
      });

      // MATHEMATICS GRADE
      await db.collection("grades").doc("grade_math").set({
        studentId: 101,
        className: "Grade 10",
        subject: "Mathematics",
        grade: "A+",
      });

      // SCIENCE GRADE
      await db.collection("grades").doc("grade_science").set({
        studentId: 101,
        className: "Grade 10",
        subject: "Science",
        grade: "A",
      });

      // UNASSIGNED SUBJECT GRADE
      await db.collection("grades").doc("grade_unassigned").set({
        studentId: 101,
        className: "Grade 10",
        subject: "Physics",
        grade: "B",
      });

      // COMMUNICATION MESSAGE
      await db.collection("communication").doc("msg_1").set({
        senderUid: "student1_uid",
        recipientUid: "teacher_uid",
        studentId: 101,
        message: "Hello Teacher",
        status: "UNREAD",
      });
    });
  });

  // TEST 1: UNAUTHENTICATED ACCESS
  it("1. Unauthenticated users cannot read grades", async function () {
    const unauthDb = testEnv
      .unauthenticatedContext()
      .firestore();

    await assertFails(
      unauthDb.collection("grades").doc("grade_math").get()
    );
  });

  // TEST 2: TEACHER SUBJECT RESTRICTION
  it("2. Teacher can read assigned subject but not unassigned subject", async function () {
    const teacherDb = testEnv
      .authenticatedContext("teacher_uid")
      .firestore();

    await assertSucceeds(
      teacherDb.collection("grades").doc("grade_math").get()
    );

    await assertFails(
      teacherDb.collection("grades").doc("grade_science").get()
    );

    await assertFails(
      teacherDb.collection("grades").doc("grade_unassigned").get()
    );
  });

  // TEST 3: STUDENT COMMUNICATION RESTRICTION
  it("3. Student cannot message another student but can message a teacher", async function () {
    const studentDb = testEnv
      .authenticatedContext("student1_uid")
      .firestore();

    // Student to student: DENIED
    await assertFails(
      studentDb.collection("communication").doc("s2s").set({
        senderUid: "student1_uid",
        recipientUid: "student2_uid",
        studentId: 101,
        message: "Hello Student",
        status: "UNREAD",
      })
    );

    // Student to teacher: ALLOWED
    await assertSucceeds(
      studentDb.collection("communication").doc("s2t").set({
        senderUid: "student1_uid",
        recipientUid: "teacher_uid",
        studentId: 101,
        message: "Hello Teacher",
        status: "UNREAD",
      })
    );
  });

  // TEST 4: MESSAGE IMMUTABILITY
  it("4. Participants can update status but cannot edit message content", async function () {
    const studentDb = testEnv
      .authenticatedContext("student1_uid")
      .firestore();

    // Status update: ALLOWED
    await assertSucceeds(
      studentDb.collection("communication").doc("msg_1").update({
        status: "READ",
      })
    );

    // Message modification: DENIED
    await assertFails(
      studentDb.collection("communication").doc("msg_1").update({
        message: "Tampered Message",
      })
    );

    // Sender identity modification: DENIED
    await assertFails(
      studentDb.collection("communication").doc("msg_1").update({
        senderUid: "student2_uid",
      })
    );
  });

  // TEST 5: STUDENT EXISTENCE AND CLASS VALIDATION
  it("5. Teacher can create grades only for existing students in assigned class", async function () {
    const teacherDb = testEnv
      .authenticatedContext("teacher_uid")
      .firestore();

    // Valid student: ALLOWED
    await assertSucceeds(
      teacherDb.collection("grades").doc("new_grade").set({
        studentId: 101,
        className: "Grade 10",
        subject: "Mathematics",
        grade: "A",
      })
    );

    // Non-existing student: DENIED
    await assertFails(
      teacherDb.collection("grades").doc("invalid_grade").set({
        studentId: 999,
        className: "Grade 10",
        subject: "Mathematics",
        grade: "A",
      })
    );

    // Student belongs to another class: DENIED
    await assertFails(
      teacherDb.collection("grades").doc("mismatch_grade").set({
        studentId: 102,
        className: "Grade 10",
        subject: "Mathematics",
        grade: "A",
      })
    );

    // Teacher tries an unassigned subject: DENIED
    await assertFails(
      teacherDb.collection("grades").doc("wrong_subject").set({
        studentId: 101,
        className: "Grade 10",
        subject: "Science",
        grade: "A",
      })
    );
  });

  // TEST 6: MULTIPLE SUBJECT TEACHER
  it("6. Multi-subject teacher can access all assigned subjects only", async function () {
    const multiTeacherDb = testEnv
      .authenticatedContext("multi_teacher_uid")
      .firestore();

    // Mathematics: ALLOWED
    await assertSucceeds(
      multiTeacherDb.collection("grades").doc("grade_math").get()
    );

    // Science: ALLOWED
    await assertSucceeds(
      multiTeacherDb.collection("grades").doc("grade_science").get()
    );

    // Physics: DENIED
    await assertFails(
      multiTeacherDb.collection("grades").doc("grade_unassigned").get()
    );

    // English grade creation: ALLOWED
    await assertSucceeds(
      multiTeacherDb.collection("grades").doc("english_grade").set({
        studentId: 101,
        className: "Grade 10",
        subject: "English",
        grade: "A",
      })
    );
  });

  // TEST 7: PROTECT TRUSTED USER PROFILE
  it("7. Teacher cannot change trusted role or subject assignments", async function () {
    const teacherDb = testEnv
      .authenticatedContext("teacher_uid")
      .firestore();

    // Safe profile update: ALLOWED
    await assertSucceeds(
      teacherDb.collection("users").doc("teacher_uid").update({
        name: "Updated Teacher Name",
      })
    );

    // Changing own role to ADMIN: DENIED
    await assertFails(
      teacherDb.collection("users").doc("teacher_uid").update({
        role: "ADMIN",
      })
    );

    // Changing subject assignments: DENIED
    await assertFails(
      teacherDb.collection("users").doc("teacher_uid").update({
        assignedSubjects: [
          "Mathematics",
          "Science",
          "English",
        ],
      })
    );

    // Changing assigned class: DENIED
    await assertFails(
      teacherDb.collection("users").doc("teacher_uid").update({
        assignedClass: "Grade 12",
      })
    );
  });
});

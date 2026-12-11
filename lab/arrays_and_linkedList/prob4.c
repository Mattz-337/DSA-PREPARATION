
#include <stdio.h>

typedef struct {
    int id;
    char name[40];
    char department[40];
} Doctor;

typedef struct {
    int id;
    char test[40];
    char result[40];
} Lab;

typedef struct {
    int id;
    char name[40];
    int doctorID;
    int labID;
} Patient;

int main() {
    Doctor doctors[] = {
        {301, "Dr. Samuel", "Cardiology"},
        {302, "Dr. Priya", "General Medicine"}
    };

    Lab labs[] = {
        {501, "ECG", "Normal"},
        {502, "Blood Sugar", "105 mg/dL"}
    };

    Patient patients[] = {
        {1001, "Daniel", 301, 501},
        {1002, "Kevin", 302, 502}
    };

    int key, found = 0;

    printf("Enter patient ID: ");
    scanf("%d", &key);

    for (int i = 0; i < 2; i++) {
        if (patients[i].id != key)
            continue;

        found = 1;

        printf("\n--- PATIENT RECORD ---\n");
        printf("Patient ID: %d\n", patients[i].id);
        printf("Patient Name: %s\n", patients[i].name);

        for (int j = 0; j < 2; j++) {
            if (doctors[j].id == patients[i].doctorID) {
                printf("Doctor: %s\n", doctors[j].name);
                printf("Department: %s\n",
                       doctors[j].department);
            }

            if (labs[j].id == patients[i].labID) {
                printf("Lab Test: %s\n", labs[j].test);
                printf("Result: %s\n", labs[j].result);
            }
        }
        break;
    }

    if (!found)
        printf("Patient record not found.\n");

    return 0;
}

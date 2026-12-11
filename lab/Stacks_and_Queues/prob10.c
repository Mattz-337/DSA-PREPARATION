
#include <stdio.h>
#include <string.h>

#define SIZE 30

char back[SIZE][100], forward[SIZE][100];
char current[100] = "Home";

int b = -1, f = -1;

void visit() {
    if (b == SIZE - 1) {
        printf("History is full.\n");
        return;
    }

    strcpy(back[++b], current);

    printf("Enter website URL: ");
    scanf("%99s", current);

    f = -1;
    printf("Opened: %s\n", current);
}

void goBack() {
    if (b == -1) {
        printf("No previous page.\n");
        return;
    }

    strcpy(forward[++f], current);
    strcpy(current, back[b--]);

    printf("Current page: %s\n", current);
}

void goForward() {
    if (f == -1) {
        printf("No forward page.\n");
        return;
    }

    strcpy(back[++b], current);
    strcpy(current, forward[f--]);

    printf("Current page: %s\n", current);
}

int main() {
    int choice;

    printf("1.Visit  2.Back  3.Forward  4.Current  5.Exit\n");

    while (1) {
        printf("\nChoice: ");
        if (scanf("%d", &choice) != 1 || choice == 5)
            break;

        switch (choice) {
            case 1: visit(); break;
            case 2: goBack(); break;
            case 3: goForward(); break;
            case 4:
                printf("Current page: %s\n", current);
                break;
            default:
                printf("Invalid choice.\n");
        }
    }

    return 0;
}

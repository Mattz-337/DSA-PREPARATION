
#include <stdio.h>
#include <string.h>

#define SIZE 30

char undo[SIZE][100], redo[SIZE][100];
int u = -1, r = -1;

void typeText() {
    if (u == SIZE - 1) {
        printf("History is full.\n");
        return;
    }

    printf("Enter text: ");
    scanf(" %99[^\n]", undo[++u]);

    r = -1;
    printf("Text added.\n");
}

void undoAction() {
    if (u == -1) {
        printf("Nothing to undo.\n");
        return;
    }

    strcpy(redo[++r], undo[u--]);
    printf("Undone: %s\n", redo[r]);
}

void redoAction() {
    if (r == -1) {
        printf("Nothing to redo.\n");
        return;
    }

    strcpy(undo[++u], redo[r--]);
    printf("Restored: %s\n", undo[u]);
}

void display() {
    printf("Current document: ");

    for (int i = 0; i <= u; i++)
        printf("%s ", undo[i]);

    printf("\n");
}

int main() {
    int choice;

    printf("1.Type  2.Undo  3.Redo  4.Display  5.Exit\n");

    while (1) {
        printf("\nChoice: ");
        if (scanf("%d", &choice) != 1 || choice == 5)
            break;

        switch (choice) {
            case 1: typeText(); break;
            case 2: undoAction(); break;
            case 3: redoAction(); break;
            case 4: display(); break;
            default: printf("Invalid choice.\n");
        }
    }

    return 0;
}

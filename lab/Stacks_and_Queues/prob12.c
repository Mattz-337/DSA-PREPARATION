
#include <stdio.h>
#define SIZE 30

int q1[SIZE], q2[SIZE];
int count = 0;

void push(int value) {
    if (count == SIZE) {
        printf("Stack Overflow\n");
        return;
    }

    q2[0] = value;

    for (int i = 0; i < count; i++)
        q2[i + 1] = q1[i];

    count++;

    for (int i = 0; i < count; i++)
        q1[i] = q2[i];

    printf("%d pushed.\n", value);
}

void pop() {
    if (count == 0) {
        printf("Stack Underflow\n");
        return;
    }

    printf("Popped: %d\n", q1[0]);

    for (int i = 1; i < count; i++)
        q1[i - 1] = q1[i];

    count--;
}

int main() {
    int choice, value;

    printf("1.Push  2.Pop  3.Peek  4.Display  5.Exit\n");

    while (1) {
        printf("\nChoice: ");
        if (scanf("%d", &choice) != 1 || choice == 5)
            break;

        switch (choice) {
            case 1:
                printf("Enter value: ");
                scanf("%d", &value);
                push(value);
                break;

            case 2:
                pop();
                break;

            case 3:
                if (count)
                    printf("Top: %d\n", q1[0]);
                else
                    printf("Stack is empty.\n");
                break;

            case 4:
                printf("Stack (Top to Bottom): ");

                for (int i = 0; i < count; i++)
                    printf("%d ", q1[i]);

                printf("\n");
                break;

            default:
                printf("Invalid choice.\n");
        }
    }

    return 0;
}


#include <stdio.h>
#define SIZE 30

int first[SIZE], second[SIZE];
int t1 = -1, t2 = -1;

void enqueue(int value) {
    if (t1 + t2 + 2 == SIZE) {
        printf("Queue is full.\n");
        return;
    }

    while (t1 >= 0)
        second[++t2] = first[t1--];

    first[++t1] = value;

    while (t2 >= 0)
        first[++t1] = second[t2--];

    printf("%d enqueued.\n", value);
}

void dequeue() {
    if (t1 == -1)
        printf("Queue is empty.\n");
    else
        printf("Dequeued: %d\n", first[t1--]);
}

void display() {
    printf("Queue (Front to Rear): ");

    for (int i = t1; i >= 0; i--)
        printf("%d ", first[i]);

    printf("\n");
}

int main() {
    int choice, value;

    printf("1.Enqueue  2.Dequeue  3.Display  4.Exit\n");

    while (1) {
        printf("\nChoice: ");
        if (scanf("%d", &choice) != 1 || choice == 4)
            break;

        switch (choice) {
            case 1:
                printf("Enter value: ");
                scanf("%d", &value);
                enqueue(value);
                break;
            case 2: dequeue(); break;
            case 3: display(); break;
            default: printf("Invalid choice.\n");
        }
    }

    return 0;
}

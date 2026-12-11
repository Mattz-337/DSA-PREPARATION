
#include <stdio.h>
#define SIZE 20

int stack[SIZE];
int top = -1;

void push(int value) {
    if (value < -50 || value > 50)
        printf("Value outside permitted range.\n");
    else if (top == SIZE - 1)
        printf("Stack Overflow\n");
    else {
        stack[++top] = value;
        printf("%d pushed successfully.\n", value);
    }
}

void pop() {
    if (top == -1)
        printf("Stack Underflow\n");
    else
        printf("Removed element: %d\n", stack[top--]);
}

void peek() {
    if (top == -1)
        printf("Stack is empty.\n");
    else
        printf("Top element: %d\n", stack[top]);
}

void display() {
    if (top == -1) {
        printf("Stack is empty.\n");
        return;
    }

    printf("Stack (Top to Bottom): ");

    for (int i = top; i >= 0; i--)
        printf("%d ", stack[i]);

    printf("\n");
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
                printf("Enter integer: ");
                scanf("%d", &value);
                push(value);
                break;
            case 2: pop(); break;
            case 3: peek(); break;
            case 4: display(); break;
            default: printf("Invalid choice.\n");
        }
    }

    return 0;
}

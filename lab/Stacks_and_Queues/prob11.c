
#include <stdio.h>
#define SIZE 50

int main() {
    int queue[SIZE], stack[SIZE];
    int front = 0, rear = 0, top = -1;
    int n;

    printf("Enter number of elements: ");
    scanf("%d", &n);

    if (n < 1 || n > SIZE)
        return 1;

    printf("Enter queue elements: ");

    for (int i = 0; i < n; i++)
        scanf("%d", &queue[rear++]);

    printf("Original queue: ");

    for (int i = front; i < rear; i++)
        printf("%d ", queue[i]);

    while (front < rear)
        stack[++top] = queue[front++];

    front = rear = 0;

    while (top >= 0)
        queue[rear++] = stack[top--];

    printf("\nReversed queue: ");

    for (int i = front; i < rear; i++)
        printf("%d ", queue[i]);

    printf("\n");

    return 0;
}


#include <stdio.h>
#include <stdlib.h>

typedef struct Node {
    int data;
    struct Node *previous;
    struct Node *next;
} Node;

Node *head = NULL;
Node *tail = NULL;

void append(int value) {
    Node *node = malloc(sizeof(Node));

    if (!node)
        exit(1);

    node->data = value;
    node->next = NULL;
    node->previous = tail;

    if (tail != NULL)
        tail->next = node;
    else
        head = node;

    tail = node;
}

void forward() {
    printf("Forward traversal: ");

    for (Node *p = head; p != NULL; p = p->next)
        printf("%d ", p->data);

    printf("\n");
}

void backward() {
    printf("Backward traversal: ");

    for (Node *p = tail; p != NULL; p = p->previous)
        printf("%d ", p->data);

    printf("\n");
}

int main() {
    int n, value;

    printf("Enter number of elements: ");
    scanf("%d", &n);

    printf("Enter elements: ");

    for (int i = 0; i < n; i++) {
        scanf("%d", &value);
        append(value);
    }

    printf("\n--- DOUBLY LINKED LIST ---\n");

    forward();
    backward();

    while (head) {
        Node *temp = head;
        head = head->next;
        free(temp);
    }

    return 0;
}

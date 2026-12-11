
#include <stdio.h>
#include <stdlib.h>

typedef struct Node {
    int value;
    struct Node *next;
} Node;

Node *head = NULL;

void insert(int value) {
    Node *newNode = malloc(sizeof(Node));

    if (newNode == NULL)
        return;

    newNode->value = value;
    newNode->next = NULL;

    if (head == NULL)
        head = newNode;
    else {
        Node *current = head;

        while (current->next != NULL)
            current = current->next;

        current->next = newNode;
    }

    printf("%d inserted.\n", value);
}

void delete(int value) {
    Node **current = &head;

    while (*current && (*current)->value != value)
        current = &(*current)->next;

    if (*current == NULL) {
        printf("Element not found.\n");
        return;
    }

    Node *temp = *current;
    *current = temp->next;
    free(temp);

    printf("%d deleted.\n", value);
}

void display() {
    Node *current = head;

    printf("List: ");

    while (current != NULL) {
        printf("%d -> ", current->value);
        current = current->next;
    }

    printf("NULL\n");
}

int main() {
    int choice, value;

    printf("1.Insert  2.Delete  3.Display  4.Exit\n");

    while (1) {
        printf("\nChoice: ");
        if (scanf("%d", &choice) != 1 || choice == 4)
            break;

        switch (choice) {
            case 1:
                printf("Enter value: ");
                scanf("%d", &value);
                insert(value);
                break;

            case 2:
                printf("Enter value to delete: ");
                scanf("%d", &value);
                delete(value);
                break;

            case 3:
                display();
                break;

            default:
                printf("Invalid choice.\n");
        }
    }

    while (head) {
        Node *temp = head;
        head = head->next;
        free(temp);
    }

    return 0;
}

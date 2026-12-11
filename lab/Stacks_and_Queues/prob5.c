
#include <stdio.h>
#include <stdlib.h>

typedef struct Order {
    int id;
    char product[50];
    struct Order *next;
} Order;

Order *front = NULL;
Order *rear = NULL;

void addOrder(int priority) {
    Order *node = malloc(sizeof(Order));

    if (!node)
        exit(1);

    printf("Order ID: ");
    scanf("%d", &node->id);

    printf("Product name: ");
    scanf(" %49[^\n]", node->product);

    node->next = NULL;

    if (front == NULL)
        front = rear = node;

    else if (priority) {
        node->next = front;
        front = node;
    }
    else {
        rear->next = node;
        rear = node;
    }

    printf("%s order placed successfully.\n",
           priority ? "Instant" : "Normal");
}

void processOrder() {
    if (front == NULL) {
        printf("No pending orders.\n");
        return;
    }

    Order *temp = front;

    printf("Processing order %d: %s\n",
           temp->id, temp->product);

    front = front->next;

    if (front == NULL)
        rear = NULL;

    free(temp);
}

void display() {
    if (front == NULL) {
        printf("No pending orders.\n");
        return;
    }

    printf("\n--- PENDING ORDERS ---\n");

    for (Order *p = front; p; p = p->next)
        printf("Order %d - %s\n", p->id, p->product);
}

int main() {
    int choice;

    printf("1.Normal Order\n2.Instant Order\n");
    printf("3.Process Order\n4.Display Orders\n5.Exit\n");

    while (1) {
        printf("\nChoice: ");
        if (scanf("%d", &choice) != 1 || choice == 5)
            break;

        switch (choice) {
            case 1: addOrder(0); break;
            case 2: addOrder(1); break;
            case 3: processOrder(); break;
            case 4: display(); break;
            default: printf("Invalid choice.\n");
        }
    }

    while (front) {
        Order *temp = front;
        front = front->next;
        free(temp);
    }

    return 0;
}


#include <stdio.h>
#define SIZE 20

typedef struct {
    int id;
    char name[60];
    char author[60];
    int pages;
    char publisher[60];
} Book;

Book books[SIZE];
int top = -1;

void show(Book b) {
    printf("ID: %d | Book: %s\n", b.id, b.name);
    printf("Author: %s | Pages: %d\n", b.author, b.pages);
    printf("Publisher: %s\n", b.publisher);
}

void push() {
    if (top == SIZE - 1) {
        printf("Stack is full.\n");
        return;
    }

    Book b;

    printf("Book ID: ");
    scanf("%d", &b.id);

    printf("Book name: ");
    scanf(" %59[^\n]", b.name);

    printf("Author: ");
    scanf(" %59[^\n]", b.author);

    printf("Number of pages: ");
    scanf("%d", &b.pages);

    printf("Publisher: ");
    scanf(" %59[^\n]", b.publisher);

    books[++top] = b;
    printf("Book added successfully.\n");
}

int main() {
    int choice;

    printf("1.Push  2.Pop  3.Peek  4.Display  5.Exit\n");

    while (1) {
        printf("\nChoice: ");
        if (scanf("%d", &choice) != 1 || choice == 5)
            break;

        if (choice == 1)
            push();

        else if (choice >= 2 && choice <= 4) {
            if (top == -1) {
                printf("Stack is empty.\n");
                continue;
            }

            if (choice == 2) {
                printf("Removed: %s\n", books[top].name);
                top--;
            }
            else if (choice == 3) {
                printf("--- TOP BOOK ---\n");
                show(books[top]);
            }
            else {
                printf("--- BOOK STACK ---\n");

                for (int i = top; i >= 0; i--) {
                    show(books[i]);
                    printf("\n");
                }
            }
        }
        else
            printf("Invalid choice.\n");
    }

    return 0;
}

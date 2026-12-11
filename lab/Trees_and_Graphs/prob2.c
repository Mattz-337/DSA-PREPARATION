
#include <stdio.h>
#include <stdlib.h>

typedef struct Node {
    int data;
    struct Node *left, *right;
} Node;

Node *insert(Node *root, int value) {
    if (root == NULL) {
        Node *node = calloc(1, sizeof(Node));

        if (!node)
            exit(1);

        node->data = value;
        return node;
    }

    if (value < root->data)
        root->left = insert(root->left, value);
    else if (value > root->data)
        root->right = insert(root->right, value);

    return root;
}

int search(Node *root, int key) {
    int comparisons = 0;

    printf("Search path: ");

    while (root != NULL) {
        comparisons++;
        printf("%d ", root->data);

        if (key == root->data) {
            printf("\nElement %d found.\n", key);
            printf("Comparisons: %d\n", comparisons);
            return 1;
        }

        if (key < root->data)
            root = root->left;
        else
            root = root->right;
    }

    printf("\nElement %d not found.\n", key);
    printf("Comparisons: %d\n", comparisons);

    return 0;
}

void clearTree(Node *root) {
    if (root) {
        clearTree(root->left);
        clearTree(root->right);
        free(root);
    }
}

int main() {
    Node *root = NULL;
    int n, value, key;

    printf("Enter number of nodes: ");
    scanf("%d", &n);

    printf("Enter node values: ");

    for (int i = 0; i < n; i++) {
        scanf("%d", &value);
        root = insert(root, value);
    }

    printf("Enter element to search: ");
    scanf("%d", &key);

    search(root, key);

    clearTree(root);
    return 0;
}


#include <stdio.h>
#include <stdlib.h>

typedef struct Node {
    int value;
    struct Node *left, *right;
} Node;

Node *createNode(int value) {
    Node *node = calloc(1, sizeof(Node));

    if (!node)
        exit(1);

    node->value = value;
    return node;
}

void insert(Node **root, int value) {
    while (*root != NULL) {
        if (value < (*root)->value)
            root = &(*root)->left;
        else if (value > (*root)->value)
            root = &(*root)->right;
        else
            return;
    }

    *root = createNode(value);
}

void inorder(Node *root) {
    if (!root)
        return;

    inorder(root->left);
    printf("%d ", root->value);
    inorder(root->right);
}

void preorder(Node *root) {
    if (!root)
        return;

    printf("%d ", root->value);
    preorder(root->left);
    preorder(root->right);
}

void postorder(Node *root) {
    if (!root)
        return;

    postorder(root->left);
    postorder(root->right);
    printf("%d ", root->value);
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
    int n, value;

    printf("Enter number of nodes: ");
    scanf("%d", &n);

    printf("Enter node values: ");

    for (int i = 0; i < n; i++) {
        scanf("%d", &value);
        insert(&root, value);
    }

    printf("\n--- BST TRAVERSALS ---\n");

    printf("Inorder   : ");
    inorder(root);

    printf("\nPreorder  : ");
    preorder(root);

    printf("\nPostorder : ");
    postorder(root);

    printf("\n");

    clearTree(root);
    return 0;
}

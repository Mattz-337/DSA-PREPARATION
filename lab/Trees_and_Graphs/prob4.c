
#include <stdio.h>
#include <stdlib.h>

#define SIZE 100

typedef struct Node {
    int data;
    struct Node *left, *right;
} Node;

Node *createNode(int value) {
    Node *node = calloc(1, sizeof(Node));

    if (!node)
        exit(1);

    node->data = value;
    return node;
}

Node *buildTree(int values[], int n, int index) {
    if (index >= n)
        return NULL;

    Node *root = createNode(values[index]);

    root->left = buildTree(values, n, 2 * index + 1);
    root->right = buildTree(values, n, 2 * index + 2);

    return root;
}

void levelOrder(Node *root) {
    if (root == NULL)
        return;

    Node *queue[SIZE];
    int front = 0, rear = 0;
    int level = 0;

    queue[rear++] = root;

    while (front < rear) {
        int nodesAtLevel = rear - front;

        printf("Level %d: ", level++);

        for (int i = 0; i < nodesAtLevel; i++) {
            Node *current = queue[front++];

            printf("%d ", current->data);

            if (current->left)
                queue[rear++] = current->left;

            if (current->right)
                queue[rear++] = current->right;
        }

        printf("\n");
    }
}

void clearTree(Node *root) {
    if (root) {
        clearTree(root->left);
        clearTree(root->right);
        free(root);
    }
}

int main() {
    int values[SIZE], n;

    printf("Enter number of nodes: ");
    scanf("%d", &n);

    if (n < 1 || n > SIZE) {
        printf("Invalid number of nodes.\n");
        return 1;
    }

    printf("Enter node values: ");

    for (int i = 0; i < n; i++)
        scanf("%d", &values[i]);

    Node *root = buildTree(values, n, 0);

    printf("\n--- LEVEL ORDER TRAVERSAL ---\n");

    levelOrder(root);

    clearTree(root);
    return 0;
}

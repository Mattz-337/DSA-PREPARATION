
#include <stdio.h>
#include <stdlib.h>
#include <string.h>
#include <ctype.h>

#define MAX 100

int priority(char c) {
    if (c == '*' || c == '/') return 2;
    if (c == '+' || c == '-') return 1;
    return 0;
}

void invalid() {
    printf("Invalid mathematical expression.\n");
    exit(1);
}

void convert(char infix[], char postfix[]) {
    char stack[MAX];
    int top = -1, k = 0, needOperand = 1;

    for (int i = 0; infix[i]; i++) {
        char c = infix[i];

        if (isspace(c))
            continue;

        if (isalnum(c)) {
            if (!needOperand) invalid();

            postfix[k++] = c;
            needOperand = 0;
        }
        else if (c == '(') {
            if (!needOperand) invalid();
            stack[++top] = c;
        }
        else if (c == ')') {
            if (needOperand) invalid();

            while (top >= 0 && stack[top] != '(')
                postfix[k++] = stack[top--];

            if (top < 0) invalid();
            top--;
        }
        else if (priority(c)) {
            if (needOperand) invalid();

            while (top >= 0 && stack[top] != '(' &&
                   priority(stack[top]) >= priority(c))
                postfix[k++] = stack[top--];

            stack[++top] = c;
            needOperand = 1;
        }
        else
            invalid();
    }

    if (needOperand) invalid();

    while (top >= 0) {
        if (stack[top] == '(') invalid();
        postfix[k++] = stack[top--];
    }

    postfix[k] = '\0';
}

double evaluate(char postfix[], char result[]) {
    double values[MAX], variable[256] = {0};
    int assigned[256] = {0};
    char expressions[MAX][300];
    int top = -1;

    for (int i = 0; postfix[i]; i++) {
        unsigned char c = postfix[i];

        if (isalnum(c)) {
            double value;

            if (isdigit(c))
                value = c - '0';
            else {
                if (!assigned[c]) {
                    printf("Enter value of %c: ", c);
                    if (scanf("%lf", &variable[c]) != 1)
                        invalid();

                    assigned[c] = 1;
                }

                value = variable[c];
            }

            values[++top] = value;
            expressions[top][0] = c;
            expressions[top][1] = '\0';
        }
        else {
            if (top < 1) invalid();

            double b = values[top];
            double a = values[top - 1];
            double answer = 0;
            char temp[300];

            switch (c) {
                case '+': answer = a + b; break;
                case '-': answer = a - b; break;
                case '*': answer = a * b; break;
                case '/':
                    if (b == 0) {
                        printf("Division by zero.\n");
                        exit(1);
                    }
                    answer = a / b;
                    break;
                default: invalid();
            }

            snprintf(temp, sizeof(temp), "(%s%c%s)",
                     expressions[top - 1], c,
                     expressions[top]);

            top--;
            values[top] = answer;
            strcpy(expressions[top], temp);
        }
    }

    if (top != 0) invalid();

    strcpy(result, expressions[top]);
    return values[top];
}

int main() {
    char infix[MAX], postfix[MAX];
    char reconstructed[300], check[MAX];

    printf("Enter infix expression: ");
    fgets(infix, sizeof(infix), stdin);

    convert(infix, postfix);
    printf("Postfix: %s\n", postfix);

    double answer = evaluate(postfix, reconstructed);

    printf("Reconstructed infix: %s\n", reconstructed);
    printf("Evaluated result: %.2f\n", answer);

    convert(reconstructed, check);

    if (strcmp(postfix, check) == 0)
        printf("Verification: Successful\n");
    else
        printf("Verification: Failed\n");

    return 0;
}

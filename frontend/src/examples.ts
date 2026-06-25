// 薯言薯语 (PotatoCC) 编译器 — 示例代码库
// 覆盖编译器支持的 C 子集全部特性，用于演示

export interface Example {
  name: string
  description: string
  code: string
}

export const examples: Example[] = [
  {
    name: '最小程序',
    description: '最简单的有效程序 — 直接返回常量',
    code: `int main() {
    return 0;
}`,
  },
  {
    name: '四则运算',
    description: '+ - * / % 及括号优先级',
    code: `int main() {
    int a;
    int b;
    int c;
    a = 3 + 4 * 5;
    b = (10 - 2) / 3;
    c = a % b;
    return c;
}`,
  },
  {
    name: '条件分支',
    description: 'if / else 多路分支与比较运算',
    code: `int main() {
    int score;
    score = 85;
    if (score >= 90) {
        return 4;
    }
    if (score >= 80) {
        return 3;
    }
    if (score >= 60) {
        return 2;
    }
    return 1;
}`,
  },
  {
    name: '循环 — while',
    description: 'while 循环累加求和',
    code: `int main() {
    int i;
    int sum;
    i = 1;
    sum = 0;
    while (i <= 10) {
        sum = sum + i;
        i = i + 1;
    }
    return sum;
}`,
  },
  {
    name: '循环 — for',
    description: 'for 循环含比较运算和逻辑表达式',
    code: `int main() {
    int i;
    int even;
    int odd;
    even = 0;
    odd = 0;
    for (i = 1; i <= 20; i = i + 1) {
        if (i % 2 == 0) {
            even = even + 1;
        }
        if (i % 2 != 0) {
            odd = odd + 1;
        }
    }
    return even;
}`,
  },
  {
    name: '函数调用',
    description: '函数定义、传参与递归',
    code: `int square(int x) {
    return x * x;
}

int factorial(int n) {
    if (n <= 1) {
        return 1;
    }
    return n * factorial(n - 1);
}

int main() {
    int a;
    int b;
    a = square(7);
    b = factorial(5);
    return a + b;
}`,
  },
  {
    name: '综合示例',
    description: '变量、控制流、函数调用混合演示',
    code: `int add(int a, int b) {
    return a + b;
}

int main() {
    int x;
    int y;
    x = 10;
    y = 20;
    return add(x, y);
}`,
  },
]

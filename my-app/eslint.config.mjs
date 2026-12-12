import js from "@eslint/js";
import tseslint from "typescript-eslint";
import nextVitals from "eslint-config-next/core-web-vitals";
import tailwind from "eslint-plugin-tailwindcss";
import stylistic from "@stylistic/eslint-plugin";
import prettier from "eslint-config-prettier";
import commentConventions from "./eslint-rules/comment-conventions.mjs";

export default tseslint.config(
  {
    ignores: [
      "**/.next/**",
      "**/out/**",
      "**/build/**",
      "**/node_modules/**",
      "**/coverage/**",
      "next-env.d.ts",
    ],
  },

  js.configs.recommended,
  ...tseslint.configs.recommended,
  ...nextVitals,

  // Conventions for all app and component files.
  {
    files: ["app/**/*.{ts,tsx}", "components/**/*.{ts,tsx}"],
    languageOptions: {
      parserOptions: {
        projectService: true, // Needed for the React component naming exception.
        tsconfigRootDir: import.meta.dirname,
      },
    },
    plugins: {
      "@stylistic": stylistic,
      local: commentConventions,
    },
    rules: {
      "@typescript-eslint/no-unused-vars": [
        "error",
        { argsIgnorePattern: "^_" },
      ],

      // Braces on the same line as the declaration.
      "@stylistic/brace-style": ["error", "1tbs", { allowSingleLine: true }],

      // Comments: capitalized, only //, punctuation, JSX format.
      "capitalized-comments": [
        "error",
        "always",
        { ignoreConsecutiveComments: true, ignorePattern: "prettier-ignore" },
      ],
      "local/comment-style": "error",

      // Naming: PascalCase types/classes, camelCase functions and variables.
      "@typescript-eslint/naming-convention": [
        "error",
        { selector: "typeLike", format: ["PascalCase"] },
        { selector: "variableLike", format: ["camelCase"], leadingUnderscore: "allow" },
      ],
    },
  },

  // React components are the exception: PascalCase allowed in .tsx files.
  {
    files: ["app/**/*.tsx", "components/**/*.tsx"],
    rules: {
      "@typescript-eslint/naming-convention": [
        "error",
        { selector: "typeLike", format: ["PascalCase"] },
        { selector: "variableLike", format: ["camelCase"], leadingUnderscore: "allow" },
        { selector: "function", format: ["camelCase", "PascalCase"] },
        { selector: "variable", types: ["function"], format: ["camelCase", "PascalCase"] },
      ],
    },
  },

  // Must stay last: turns off rules that conflict with Prettier.
  prettier
);
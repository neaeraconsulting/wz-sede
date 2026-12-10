import js from "@eslint/js";
import globals from "globals";
import reactPlugin from "eslint-plugin-react";
import reactHooks from "eslint-plugin-react-hooks";
import reactRefresh from "eslint-plugin-react-refresh";
import eslint from "typescript-eslint";
import prettier from "eslint-plugin-prettier";

export default [...eslint.config(
  {
    ignores: ["dist", "coverage"]
  },
  {
    extends: [js.configs.recommended, ...eslint.configs.recommended],
    files: ["**/*.{ts,tsx}"],
    languageOptions: {
      ecmaVersion: 2020,
      globals: globals.browser,
    },
    plugins: {
      "react-hooks": reactHooks,
      "react-refresh": reactRefresh,
      prettier,
    },
    rules: {
      ...reactHooks.configs.recommended.rules,
      "react-refresh/only-export-components": [
        "warn",
        {
          allowConstantExport: true
        },
      ],
      'react/function-component-definition': ['error', {
        namedComponents: ['arrow-function'], 
        unnamedComponents: ['arrow-function']
      }],
      "prettier/prettier": "warn",
    },
  },), {
  ...reactPlugin.configs.flat.recommended,
  settings: {
    react: {
      version: 'detect'
    }
  }
},
reactPlugin.configs.flat['jsx-runtime'],
]
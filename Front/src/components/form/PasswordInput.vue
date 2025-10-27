<template>
  <div class="form-group">
    <label v-if="label" :for="id" class="form-label">{{ label }}</label>
    <div class="input-wrapper">
      <input 
        :id="id"
        :type="showPassword ? 'text' : 'password'" 
        :value="modelValue"
        @input="$emit('update:modelValue', $event.target.value)"
        :class="['form-input', { 'input-error': error, 'input-success': success, 'input-disabled': disabled }]"
        :placeholder="placeholder" 
        :disabled="disabled"
        :readonly="readonly"
        :required="required"
        @focus="$emit('focus', $event)"
        @blur="$emit('blur', $event)"
      >
      <i 
        :class="['fas', 'password-toggle', showPassword ? 'fa-eye-slash' : 'fa-eye']" 
        @click="togglePasswordVisibility"
      ></i>
    </div>
    <div v-if="error" class="error-message">{{ error }}</div>
    <div v-if="helpText" class="help-text">{{ helpText }}</div>
  </div>
</template>

<script>
export default {
  name: 'PasswordInput',
  props: {
    id: {
      type: String,
      required: true
    },
    label: {
      type: String,
      default: ''
    },
    modelValue: {
      type: String,
      default: ''
    },
    placeholder: {
      type: String,
      default: ''
    },
    disabled: {
      type: Boolean,
      default: false
    },
    readonly: {
      type: Boolean,
      default: false
    },
    required: {
      type: Boolean,
      default: false
    },
    error: {
      type: String,
      default: ''
    },
    success: {
      type: Boolean,
      default: false
    },
    helpText: {
      type: String,
      default: ''
    }
  },
  emits: ['update:modelValue', 'focus', 'blur'],
  data() {
    return {
      showPassword: false
    }
  },
  methods: {
    togglePasswordVisibility() {
      this.showPassword = !this.showPassword
    }
  }
}
</script>

<style scoped>
.form-group {
  margin-bottom: 2rem;
}

.form-label {
  display: block;
  margin-bottom: 0.8rem;
  font-size: 1.4rem;
  font-weight: 500;
  color: var(--text-dark);
}

.input-wrapper {
  position: relative;
}

.form-input {
  width: 100%;
  padding: 1.2rem 1.6rem;
  border: 1px solid var(--border-color);
  border-radius: 0.8rem;
  font-size: 1.6rem;
  transition: var(--transition);
  background: var(--white);
  box-sizing: border-box;
  padding-right: 4rem;
}

.form-input:focus {
  outline: none;
  border-color: var(--primary-color);
  box-shadow: 0 0 0 3px rgba(10, 132, 255, 0.1);
}

.form-input.input-error {
  border-color: var(--danger-red);
}

.form-input.input-success {
  border-color: var(--success-green);
}

.form-input.input-disabled {
  background: var(--bg-light);
  cursor: not-allowed;
}

.password-toggle {
  position: absolute;
  right: 1.6rem;
  top: 50%;
  transform: translateY(-50%);
  color: var(--text-light);
  cursor: pointer;
  font-size: 1.6rem;
  transition: var(--transition);
}

.password-toggle:hover {
  color: var(--primary-color);
}

.error-message {
  color: var(--danger-red);
  font-size: 1.2rem;
  margin-top: 0.5rem;
}

.help-text {
  color: var(--text-light);
  font-size: 1.2rem;
  margin-top: 0.5rem;
}
</style>
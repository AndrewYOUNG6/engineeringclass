<template>
  <div class="form-group">
    <label :for="id" class="form-label">{{ label }}</label>
    <div class="input-with-icon">
      <i :class="iconClass"></i>
      <input 
        :type="type" 
        :id="id" 
        :value="modelValue"
        @input="handleInput"
        class="form-input" 
        :class="{ error: error, success: success, 'has-button': showButton }"
        :placeholder="placeholder" 
        :required="required"
        :maxlength="maxlength"
        :pattern="pattern"
        @focus="$emit('focus')"
      >
      <button v-if="showButton" type="button" class="btn btn-sm btn-secondary" :disabled="buttonDisabled" @click="onButtonClick">
        {{ buttonText }}
      </button>
    </div>
    <div v-if="error" class="error-message">{{ error }}</div>
  </div>
</template>

<script>
export default {
  name: 'TextInput',
  props: {
    id: {
      type: String,
      required: true
    },
    label: {
      type: String,
      required: true
    },
    modelValue: {
      type: [String, Number],
      required: true
    },
    type: {
      type: String,
      default: 'text'
    },
    error: {
      type: String,
      default: ''
    },
    success: {
      type: Boolean,
      default: false
    },
    placeholder: {
      type: String,
      required: true
    },
    required: {
      type: Boolean,
      default: false
    },
    iconClass: {
      type: String,
      default: 'fas fa-envelope'
    },
    maxlength: {
      type: [String, Number],
      default: null
    },
    pattern: {
      type: String,
      default: null
    },
    showButton: {
      type: Boolean,
      default: false
    },
    buttonText: {
      type: String,
      default: ''
    },
    buttonDisabled: {
      type: Boolean,
      default: false
    }
  },
  emits: ['update:modelValue', 'focus', 'buttonClick', 'input'],
  methods: {
    handleInput(event) {
      this.$emit('input', event);
      this.$emit('update:modelValue', event.target.value);
    },
    onButtonClick() {
      this.$emit('buttonClick');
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

.form-input {
  width: 100%;
  padding: 1.2rem 1.6rem;
  border: 1px solid var(--border-color);
  border-radius: 0.8rem;
  font-size: 1.6rem;
  transition: var(--transition);
  background: var(--white);
}

.form-input:focus {
  outline: none;
  border-color: var(--primary-color);
  box-shadow: 0 0 0 3px rgba(10, 132, 255, 0.1);
}

.form-input.error {
  border-color: var(--danger-red);
}

.form-input.success {
  border-color: var(--success-green);
}

.input-with-icon {
  position: relative;
}

.input-with-icon .form-input {
  padding-left: 4rem;
  padding-right: 1.6rem;
}

.input-with-icon .form-input.has-button {
  padding-right: 14rem;
}

.input-icon {
  position: absolute;
  left: 1.6rem;
  top: 50%;
  transform: translateY(-50%);
  color: var(--text-light);
  font-size: 1.6rem;
}

.btn {
  padding: 1.2rem 2.4rem;
  border-radius: 0.8rem;
  font-size: 1.6rem;
  font-weight: 600;
  cursor: pointer;
  transition: var(--transition);
  border: 1px solid transparent;
  display: inline-flex;
  align-items: center;
  justify-content: center;
  width: 100%;
  text-decoration: none;
}

.btn-secondary {
  background: var(--bg-light);
  color: var(--text-medium);
  border-color: var(--border-color);
  position: absolute;
  right: 0.8rem;
  top: 50%;
  transform: translateY(-50%);
  padding: 0.6rem 1rem;
  font-size: 1.2rem;
  min-width: auto;
  width: auto;
  white-space: nowrap;
  z-index: 10;
}

.btn-secondary:hover {
  background: var(--bg-soft);
}

.btn-secondary:disabled {
  background: #f5f5f5;
  color: #bfbfbf;
  cursor: not-allowed;
}

.btn-sm {
  font-size: 1.4rem;
  padding: 0.8rem 1.6rem;
}

.error-message {
  color: var(--danger-red);
  font-size: 1.2rem;
  margin-top: 0.5rem;
}
</style>
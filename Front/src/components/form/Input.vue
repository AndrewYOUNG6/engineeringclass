<template>
  <div class="form-group">
    <label v-if="label" :for="id" class="form-label">{{ label }}</label>
    <div class="input-wrapper">
      <input 
        :id="id"
        :type="type" 
        :value="modelValue"
        @input="handleInput"
        :class="['form-input', { 'input-error': error, 'input-success': success, 'input-disabled': disabled }]"
        :placeholder="placeholder" 
        :disabled="disabled"
        :readonly="readonly"
        :required="required"
        :maxlength="maxlength"
        :min="min"
        :max="max"
        @focus="$emit('focus', $event)"
        @blur="$emit('blur', $event)"
      >
      <span v-if="suffix" class="input-suffix">{{ suffix }}</span>
    </div>
    <div v-if="error" class="error-message">{{ error }}</div>
    <div v-if="helpText" class="help-text">{{ helpText }}</div>
  </div>
</template>

<script>
export default {
  name: 'Input',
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
      type: [String, Number],
      default: ''
    },
    type: {
      type: String,
      default: 'text'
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
    maxlength: {
      type: [String, Number],
      default: null
    },
    min: {
      type: [String, Number],
      default: null
    },
    max: {
      type: [String, Number],
      default: null
    },
    helpText: {
      type: String,
      default: ''
    },
    suffix: {
      type: String,
      default: ''
    }
  },
  emits: ['update:modelValue', 'focus', 'blur', 'input'],
  methods: {
    handleInput(event) {
      this.$emit('input', event);
      this.$emit('update:modelValue', event.target.value);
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

.input-suffix {
  position: absolute;
  right: 1.6rem;
  top: 50%;
  transform: translateY(-50%);
  color: var(--text-light);
  font-size: 1.4rem;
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
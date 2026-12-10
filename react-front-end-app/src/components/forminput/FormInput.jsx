//import "./FormInput.css";
function FormInput({
    label,
    type,
    name,
    value,
    onChange,
    placeholder,
    ...inputProps
}) {
    return (
        <label>
            {label}
            <input
                type={type}
                name={name}
                value={value}
                onChange={onChange}
                placeholder={placeholder}
                {...inputProps}
            />
        </label>
    );
}

export default FormInput;

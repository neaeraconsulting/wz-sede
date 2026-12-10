import React from "react"
import {
  useFieldArray,
  Control,
  UseFormRegister,
  FieldErrors,
  UseFormSetValue,
} from "react-hook-form"
import type {
  ProjectContactPutDto as Contact,
  ProjectPutDto as ProjectFormData,
} from "@client-api"
import { Button } from "../../shared/Button"
import { FaPlus } from "react-icons/fa6"
import { useContactTypes } from "../../../hooks/useContactTypes"
import { ContactFormSection } from "./contacts/ContactFormSection"

export interface ContactsFormProps {
  control: Control<ProjectFormData>
  register: UseFormRegister<ProjectFormData>
  errors: FieldErrors<ProjectFormData>
  setValue: UseFormSetValue<ProjectFormData>
}

export const ContactsForm: React.FC<ContactsFormProps> = ({
  control,
  register,
  errors,
  setValue,
}) => {
  const { contactTypes } = useContactTypes()

  const { fields, append, remove } = useFieldArray({
    control,
    name: "contacts",
  })

  const contactTypeOptions = [
    { value: 0, label: "Select type" },
    ...contactTypes.map((type) => ({
      value: type.id || 0,
      label: type.name || "Unknown",
    })),
  ]

  const addNewContact = () => {
    append({
      contact: {
        email: "",
        firstName: "",
        lastName: "",
        phone: "",
      },
      contactType: {
        id: 0,
        name: "",
      },
    } as Contact)
  }

  return (
    <div>
      {fields.map((field, idx) => {
        const contactErrors = errors.contacts

        return (
          <ContactFormSection
            key={field.id}
            fieldId={field.id}
            idx={idx}
            control={control}
            register={register}
            contactErrors={contactErrors}
            contactTypeOptions={contactTypeOptions}
            setValue={setValue}
            onRemove={() => remove(idx)}
          />
        )
      })}

      <Button icon={<FaPlus />} onClick={addNewContact}>
        Add Contact
      </Button>
    </div>
  )
}

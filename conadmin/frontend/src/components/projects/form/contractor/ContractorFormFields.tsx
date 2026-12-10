import React from "react"
import { UseFormRegister, FieldErrors } from "react-hook-form"
import { TbRefresh } from "react-icons/tb"
import { Button } from "../../../shared/Button"
import FloatingLabelInput from "../../../shared/forms/FloatingLabelInput"
import type { ProjectPutDto as ProjectFormData } from "@client-api"

interface ContractorFormFieldsProps {
  register: UseFormRegister<ProjectFormData>
  errors: FieldErrors<ProjectFormData>
  hasChanges: boolean
  onReset: () => void
  onClear: () => void
}

export const ContractorFormFields: React.FC<ContractorFormFieldsProps> = ({
  register,
  errors,
  hasChanges,
  onReset,
  onClear,
}) => {
  return (
    <div>
      <div className="space-y-4">
        <div className="grid grid-cols-3 gap-4">
          <div className="col-span-2">
            <FloatingLabelInput
              id="contractor-name"
              placeholder="Enter contractor name"
              labelText="Company Name"
              className="w-full"
              {...register("contractor.name", {
                required: "Contractor name is required",
              })}
              error={errors.contractor?.name}
              background="page"
            />
          </div>
          <FloatingLabelInput
            id="contractor-phone"
            placeholder="Phone number"
            labelText="Phone"
            {...register("contractor.phone")}
            error={errors.contractor?.phone}
            background="page"
          />
        </div>
        <div className="grid grid-cols-2 gap-4">
          <FloatingLabelInput
            id="contractor-addr1"
            placeholder="Street address"
            labelText="Address Line 1"
            {...register("contractor.addr1")}
            error={errors.contractor?.addr1}
            background="page"
          />
          <FloatingLabelInput
            id="contractor-addr2"
            placeholder="Apt, suite, etc."
            labelText="Address Line 2"
            {...register("contractor.addr2")}
            error={errors.contractor?.addr2}
            background="page"
          />
        </div>

        <div className="bg-page grid grid-cols-3 gap-4">
          <FloatingLabelInput
            id="contractor-city"
            placeholder="City"
            labelText="City"
            {...register("contractor.city")}
            error={errors.contractor?.city}
            background="page"
          />
          <FloatingLabelInput
            id="contractor-state"
            placeholder="State"
            labelText="State"
            {...register("contractor.state")}
            error={errors.contractor?.state}
            background="page"
          />
          <FloatingLabelInput
            id="contractor-zip"
            placeholder="ZIP code"
            labelText="ZIP Code"
            {...register("contractor.zip")}
            error={errors.contractor?.zip}
            background="page"
          />
        </div>
      </div>

      <div className="mt-4 flex justify-end gap-2">
        {hasChanges && (
          <Button
            type="button"
            onClick={onReset}
            title="Reset contractor changes"
            aria-label="Reset contractor changes">
            <TbRefresh className="h-4 w-4" />
          </Button>
        )}
        <Button
          type="button"
          onClick={onClear}
          title="Clear contractor"
          aria-label="Clear contractor">
          Clear
        </Button>
      </div>
    </div>
  )
}
